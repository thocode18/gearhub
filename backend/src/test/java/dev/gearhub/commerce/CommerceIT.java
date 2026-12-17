package dev.gearhub.commerce;

import static org.junit.jupiter.api.Assertions.*;

import dev.gearhub.auth.*;
import dev.gearhub.common.*;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import java.net.URI;
import java.net.http.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "gearhub.jwt-secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
      "gearhub.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
      "management.health.mail.enabled=false",
      "gearhub.secure-cookie=false",
      "gearhub.mock-payments=true",
      "gearhub.elastic-enabled=false",
      "gearhub.bootstrap-email=",
      "gearhub.bootstrap-password=",
      "gearhub.vnpay.merchant=TESTSHOP",
      "gearhub.vnpay.secret=test-secret"
    })
class CommerceIT {
  static PostgreSQLContainer postgres;

  @DynamicPropertySource
  static void database(DynamicPropertyRegistry r) {
    String url = System.getenv("TEST_DATABASE_URL");
    if (url == null || url.isBlank()) {
      postgres = new PostgreSQLContainer("postgres:17.6");
      postgres.start();
      r.add("spring.datasource.url", postgres::getJdbcUrl);
      r.add("spring.datasource.username", postgres::getUsername);
      r.add("spring.datasource.password", postgres::getPassword);
    } else {
      r.add("spring.datasource.url", () -> url);
      r.add(
          "spring.datasource.username",
          () -> System.getenv().getOrDefault("TEST_DATABASE_USER", "gearhub"));
      r.add(
          "spring.datasource.password",
          () -> System.getenv().getOrDefault("TEST_DATABASE_PASSWORD", "gearhub-test"));
    }
  }

  @Autowired Db db;
  @Autowired OrderService orders;
  @Autowired AuthService auth;
  @Autowired Tokens tokens;
  @Autowired PaymentService payments;
  @MockitoBean JavaMailSender mail;
  @LocalServerPort int port;
  static final UUID SKU = UUID.fromString("20000000-0000-0000-0000-000000000001");
  UUID user, address;

  @BeforeEach
  void setup() {
    db.exec("truncate accounts cascade");
    db.exec("update skus set reserved=0,stock=10");
    db.exec("update coupons set used=0");
    user = customer();
    address = address(user);
  }

  UUID customer() {
    UUID id = UUID.randomUUID();
    db.exec(
        "insert into accounts(id,email,name,role,verified) values(?,?,'Test','CUSTOMER',true)",
        id,
        id + "@example.test");
    return id;
  }

  UUID address(UUID uid) {
    UUID id = UUID.randomUUID();
    db.exec(
        "insert into addresses(id,account_id,recipient,phone,line) values(?,?,'Test','0901234567','Test address')",
        id,
        uid);
    return id;
  }

  OrderService.Checkout checkout(UUID aid, String method) {
    return new OrderService.Checkout(aid, method, "", List.of(new OrderService.Line(SKU, 1)));
  }

  Map<String, Object> order(String method) {
    return orders.checkout(user, UUID.randomUUID().toString(), checkout(address, method));
  }

  UUID oid(Map<String, Object> order) {
    return Db.id(order.get("id"));
  }

  UUID payment(UUID oid) {
    return Db.id(db.one("select id from payments where order_id=?", oid).get("id"));
  }

  long reserved() {
    return Db.number(db.one("select reserved from skus where id=?", SKU), "reserved");
  }

  String bearer(UUID uid) {
    UUID sid = UUID.randomUUID();
    db.exec(
        "insert into sessions(id,account_id,expires_at) values(?,?,now()+interval '1 hour')",
        sid,
        uid);
    return tokens.issue(uid, sid);
  }

  HttpResponse<String> http(String method, String path, String token, String body)
      throws Exception {
    var builder =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json");
    if (token != null) builder.header("Authorization", "Bearer " + token);
    return HttpClient.newHttpClient()
        .send(
            builder
                .method(
                    method,
                    body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build(),
            HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void twoBuyersCannotReserveLastItem() throws Exception {
    db.exec("update skus set stock=1 where id=?", SKU);
    UUID second = customer(), secondAddress = address(second);
    var start = new CountDownLatch(1);
    try (var executor = Executors.newFixedThreadPool(2)) {
      Callable<Boolean> first =
          () -> {
            start.await();
            try {
              orders.checkout(user, UUID.randomUUID().toString(), checkout(address, "COD"));
              return true;
            } catch (Problem e) {
              assertEquals("OUT_OF_STOCK", e.code);
              return false;
            }
          };
      Callable<Boolean> other =
          () -> {
            start.await();
            try {
              orders.checkout(second, UUID.randomUUID().toString(), checkout(secondAddress, "COD"));
              return true;
            } catch (Problem e) {
              assertEquals("OUT_OF_STOCK", e.code);
              return false;
            }
          };
      var a = executor.submit(first);
      var b = executor.submit(other);
      start.countDown();
      assertNotEquals(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS));
      assertEquals(1, reserved());
      long orderCount = Db.number(
      db.one("select count(*) as total from orders where account_id in (?, ?)", user, second),
      "total");
      assertEquals(1, orderCount);
    }
  }

  @Test
  void idempotencyRetryAndChangedPayload() {
    String key = UUID.randomUUID().toString();
    var input = checkout(address, "COD");
    var a = orders.checkout(user, key, input);
    var b = orders.checkout(user, key, input);
    assertEquals(a.get("id"), b.get("id"));
    assertEquals(1, reserved());
    var problem = assertThrows(Problem.class, () -> orders.checkout(user, key, checkout(address, "MOCK")));
    assertEquals(409, problem.status);
    assertEquals("KEY_REUSED", problem.code);
    assertEquals(1, reserved());
  }

  @Test
  void forgedPriceDoesNotChangeServerTotal() throws Exception {
    String body =
        db.json(
            Map.of(
                "addressId",
                address,
                "method",
                "COD",
                "coupon",
                "",
                "items",
                List.of(Map.of("skuId", SKU, "quantity", 1, "price", 1)),
                "total",
                1));
    var request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/orders"))
            .header("Authorization", "Bearer " + bearer(user))
            .header("Content-Type", "application/json")
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
    var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    assertEquals(200, response.statusCode(), response.body());
    assertEquals(1920000, Db.number(db.object(response.body()), "total"));
  }

  @Test
  void callbackDuplicatesCannotDoubleCharge() {
    var o = order("MOCK");
    UUID id = oid(o), pid = payment(id);
    long total = Db.number(o, "total");
    orders.settle(pid, total, true, "receipt-1");
    orders.settle(pid, total, true, "receipt-1");
    assertEquals(1, reserved());
    assertEquals("PLACED", orders.detail(id, user, false).get("status"));
    assertEquals("PAID", orders.detail(id, user, false).get("payment_status"));
  }

  @Test
  void latePaymentRequiresRefundWithoutReservation() {
    var o = order("MOCK");
    UUID id = oid(o);
    db.exec("update orders set expires_at=now()-interval '1 second' where id=?", id);
    orders.settle(payment(id), Db.number(o, "total"), true, "receipt-late");
    assertEquals(0, reserved());
    var result = orders.detail(id, user, false);
    assertEquals("EXPIRED", result.get("status"));
    assertEquals("REFUND_REQUIRED", result.get("payment_status"));
  }

  @Test
  void latePaymentAfterExpiryKeepsSecondBuyersReservation() {
    db.exec("update skus set stock=1 where id=?", SKU);
    var firstOrder = order("MOCK");
    UUID firstId = oid(firstOrder);
    db.exec("update orders set expires_at=now()-interval '1 second' where id=?", firstId);
    orders.expireOrders();

    UUID second = customer();
    orders.checkout(second, UUID.randomUUID().toString(), checkout(address(second), "COD"));

    orders.settle(payment(firstId), Db.number(firstOrder, "total"), true, "receipt-late");
    var result = orders.detail(firstId, user, false);

    // Viết ba assertion ở đây.
    assertEquals("EXPIRED", result.get("status"));
    assertEquals("REFUND_REQUIRED", result.get("payment_status"));
    assertEquals(1, reserved());
  }

  @Test
  void failureReleasesStockOnlyOnce() {
    var o = order("MOCK");
    UUID id = oid(o);
    orders.settle(payment(id), Db.number(o, "total"), false, "failed");
    orders.settle(payment(id), Db.number(o, "total"), false, "failed");
    assertEquals(0, reserved());
    assertEquals("CANCELLED", orders.detail(id, user, false).get("status"));
  }

  @Test
  void forgedSignatureAndWrongAmountCannotMarkPaid() {
    var o = order("VNPAY");
    assertThrows(Problem.class, () -> orders.settle(payment(oid(o)), 1, true, "bad"));
    assertEquals(
        "97",
        payments
            .ipn(Map.of("vnp_TxnRef", payment(oid(o)).toString(), "vnp_SecureHash", "fake"))
            .get("RspCode"));
    assertEquals("PENDING", orders.detail(oid(o), user, false).get("payment_status"));
  }

  @Test
  void validVnpayIpnIsIdempotent() {
    var o = order("VNPAY");
    var params = new TreeMap<String, String>();
    params.put("vnp_TmnCode", "TESTSHOP");
    params.put("vnp_TxnRef", payment(oid(o)).toString());
    params.put("vnp_Amount", Long.toString(Db.number(o, "total") * 100));
    params.put("vnp_ResponseCode", "00");
    params.put("vnp_TransactionStatus", "00");
    params.put("vnp_TransactionNo", "123456");
    params.put(
        "vnp_SecureHash", PaymentService.sign("test-secret", PaymentService.canonical(params)));
    
    assertEquals("00", payments.ipn(params).get("RspCode"));
    assertEquals(1,  Db.number(
                db.one(
                    "select count(*) message from notifications where order_id=? and account_id=? and message = ?",
                    oid(o),
                    user,
                    "Đã nhận thanh toán."),
                "message"));
    assertEquals("02", payments.ipn(params).get("RspCode"));
    assertEquals(1,  Db.number(
                db.one(
                    "select count(*) message from notifications where order_id=? and account_id=? and message = ?",
                    oid(o),
                    user,
                    "Đã nhận thanh toán."),
                "message"));
    assertEquals(1, reserved());
  }

  @Test
  void cancellationAndDeliveryReleaseExactlyOnce() {
    var o = order("COD");
    orders.transition(oid(o), user, false, "CANCELLED");
    orders.transition(oid(o), user, false, "CANCELLED");
    assertEquals(0, reserved());
    var sold = order("COD");
    orders.transition(oid(sold), user, true, "CONFIRMED");
    orders.transition(oid(sold), user, true, "SHIPPING");
    orders.transition(oid(sold), user, true, "DELIVERED");
    assertEquals(0, reserved());
    assertEquals(9, Db.number(db.one("select stock from skus where id=?", SKU), "stock"));
    assertThrows(Problem.class, () -> orders.transition(oid(sold), user, true, "CANCELLED"));
  }

  @Test
  void otherCustomerCannotReadOrCancelOrder() throws Exception {
    var o = order("COD");
    String other = bearer(customer());
    var response = http("GET", "/api/v1/orders/" + oid(o), other, null);
    assertEquals(404, response.statusCode()); 
    var error = db.object(response.body());
    assertEquals("NOT_FOUND", error.get("code"));
    assertFalse(error.containsKey("items"));
    assertEquals(
        404, http("POST", "/api/v1/orders/" + oid(o) + "/cancel", other, null).statusCode());
    assertEquals(403, http("GET", "/api/v1/staff/orders", other, null).statusCode());
  }

  @Test
  void refreshReuseRevokesWholeSession() {
    var session = auth.completeLogin(db.one("select * from accounts where id=?", user));
    String old = session.get("refreshToken").toString();
    var rotated = auth.refresh(old);
    assertThrows(Problem.class, () -> auth.refresh(old));
    assertThrows(Problem.class, () -> auth.refresh(rotated.get("refreshToken").toString()));
  }

  @Test
  void revokedJwtAndMissingCsrfAreRejected() throws Exception {
    String token = bearer(user);
    db.exec("update sessions set revoked=true where account_id=?", user);
    assertEquals(401, http("GET", "/api/v1/orders", token, null).statusCode());
    assertEquals(403, http("POST", "/api/v1/auth/refresh", null, null).statusCode());
  }

  @Test
  void mfaRecoveryCodesAreSingleUse() throws Exception {
    String secret = auth.mfaSetup(user).get("secret").toString();
    String code = new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30);
    var recovery = auth.mfaConfirm(user, code);
    var account = db.one("select * from accounts where id=?", user);
    var challenge = auth.completeLogin(account);
    assertEquals(true, challenge.get("mfaRequired"));
    String backup = ((List<?>) recovery.get("recoveryCodes")).getFirst().toString();
    assertNotNull(
        auth.mfaChallenge(challenge.get("challenge").toString(), backup).get("accessToken"));
    var second = auth.completeLogin(account);
    Problem error = assertThrows(
        Problem.class, () -> auth.mfaChallenge(second.get("challenge").toString(), backup));
    assertEquals("INVALID_MFA", error.code);
    var third = auth.completeLogin(account);
    Problem error2 = assertThrows(
        Problem.class, () -> auth.mfaChallenge(third.get("challenge").toString(), "invalid-code"));
    assertEquals("INVALID_MFA", error2.code);
  }

  @Test
  void businessPersistsWhenElasticDisabled() {
    var o = order("COD");
    assertTrue(Db.number(db.one("select count(*) total from outbox"), "total") > 0);
    assertEquals(
        1,
        Db.number(
            db.one(
                "select count(*) total from notifications where order_id=? and account_id=?",
                oid(o),
                user),
            "total"));
  }

  @Test
  void expirationJobReleasesOnlyOnce() {
    var o = order("MOCK");
    db.exec("update orders set expires_at=now()-interval '1 second' where id=?", oid(o));
    orders.expireOrders();
    orders.expireOrders();
    assertEquals(0, reserved());
    assertEquals("EXPIRED", orders.detail(oid(o), user, false).get("status"));
  }

  @Autowired dev.gearhub.catalog.CatalogService catalog;
  @Autowired org.springframework.transaction.support.TransactionTemplate tx;

  @Test
  void outboxRetriesAfterSearchServerFailure() throws Exception {
    db.exec("truncate outbox");
    db.exec("insert into outbox(product_id) values('10000000-0000-0000-0000-000000000001')");
    var available = new java.util.concurrent.atomic.AtomicBoolean(false);
    var server =
        com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          exchange.getRequestBody().readAllBytes();
          exchange.getResponseHeaders().set("X-Elastic-Product", "Elasticsearch");
          exchange.getResponseHeaders().set("Content-Type", "application/json");
          if (exchange.getRequestMethod().equals("HEAD")) {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
          }
          String body =
              available.get()
                  ? "{\"_index\":\"gearhub-products\",\"_id\":\"10000000-0000-0000-0000-000000000001\",\"_version\":1,\"result\":\"created\",\"_shards\":{\"total\":1,\"successful\":1,\"failed\":0},\"_seq_no\":0,\"_primary_term\":1}"
                  : "{\"error\":{\"type\":\"unavailable\",\"reason\":\"test outage\"},\"status\":503}";
          byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(available.get() ? 200 : 503, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    server.start();
    var search =
        new dev.gearhub.search.SearchService(
            db,
            tx,
            catalog,
            true,
            "http://127.0.0.1:" + server.getAddress().getPort(),
            "gearhub-products");
    try {
      search.drain();
      assertEquals(1, Db.number(db.one("select attempts from outbox"), "attempts"));
      available.set(true);
      db.exec("update outbox set available_at=now()");
      search.drain();
      assertEquals(0, Db.number(db.one("select count(*) total from outbox"), "total"));
    } finally {
      search.close();
      server.stop(0);
    }
  }

  @Test
  void sessionBeforeMfaEnrollmentCannotBypassMfa() throws Exception {
    String old = bearer(user);
    String secret = auth.mfaSetup(user).get("secret").toString();
    auth.mfaConfirm(
        user, new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30));
    assertEquals(401, http("GET", "/api/v1/orders", old, null).statusCode());
  }

  @Autowired OAuthSuccess oauth;

  @Test
  @org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(
      named = "TEST_ELASTIC_URL",
      matches = ".+")
  void realElasticsearchIndexesVietnameseAndToleratesTypos() throws Exception {
    String url = System.getenv("TEST_ELASTIC_URL"), index = "gearhub-it-" + UUID.randomUUID();
    var search = new dev.gearhub.search.SearchService(db, tx, catalog, true, url, index);
    var client = co.elastic.clients.elasticsearch.ElasticsearchClient.of(b -> b.host(url));
    try {
      search.reindex();
      search.drain();
      client.indices().refresh(r -> r.index(index));
      var folded = search.search("ban phim", "", "", "relevance", 0, 12);
      assertEquals("elasticsearch", folded.get("engine"));
      assertTrue(((Number) folded.get("total")).longValue() >= 2);
      var typo = search.search("keychorn", "", "", "relevance", 0, 12);
      assertEquals("elasticsearch", typo.get("engine"));
      assertTrue(((Number) typo.get("total")).longValue() >= 2);
    } finally {
      search.close();
      client.indices().delete(r -> r.index(index));
      client.close();
    }
  }

  @Test
  void vnpayRejectsSignedWrongMerchantAmountMissingOrderAndProviderFailure() {
    var o = order("VNPAY");
    UUID pid = payment(oid(o));
    var values = new TreeMap<String, String>();
    values.put("vnp_TmnCode", "WRONG");
    values.put("vnp_TxnRef", pid.toString());
    values.put("vnp_Amount", Long.toString(Db.number(o, "total") * 100));
    values.put("vnp_ResponseCode", "00");
    values.put("vnp_TransactionStatus", "00");
    values.put("vnp_TransactionNo", "999");
    assertEquals("97", payments.ipn(signed(values)).get("RspCode"));
    values.put("vnp_TmnCode", "TESTSHOP");
    values.put("vnp_Amount", "100");
    assertEquals("04", payments.ipn(signed(values)).get("RspCode"));
    values.put("vnp_Amount", Long.toString(Db.number(o, "total") * 100));
    values.put("vnp_TxnRef", UUID.randomUUID().toString());
    assertEquals("01", payments.ipn(signed(values)).get("RspCode"));
    values.put("vnp_TxnRef", "invalid");
    assertEquals("01", payments.ipn(signed(values)).get("RspCode"));
    values.put("vnp_TxnRef", pid.toString());
    values.put("vnp_ResponseCode", "24");
    assertEquals("00", payments.ipn(signed(values)).get("RspCode"));
    assertEquals("CANCELLED", orders.detail(oid(o), user, false).get("status"));
    assertEquals("97", payments.ipn(Map.of()).get("RspCode"));
  }

  Map<String, String> signed(Map<String, String> values) {
    var params = new TreeMap<String, String>(values);
    params.remove("vnp_SecureHash");
    params.put(
        "vnp_SecureHash", PaymentService.sign("test-secret", PaymentService.canonical(params)));
    return params;
  }

  @Test
  void signedLinkUsesServerAmountAndMockMustBeEnabled() {
    var online = order("VNPAY");
    String url = payments.link(oid(online), user, "127.0.0.1").get("url").toString();
    assertTrue(url.startsWith("https://sandbox.vnpayment.vn/"));
    assertTrue(url.contains("vnp_Amount=" + Db.number(online, "total") * 100));
    assertTrue(url.contains("vnp_SecureHash="));
    var disabled =
        new PaymentService(
            db, orders, "", "", "https://sandbox.vnpayment.vn/", "http://localhost", false);
    assertEquals("99", disabled.ipn(Map.of()).get("RspCode"));
    assertThrows(Problem.class, () -> disabled.link(oid(online), user, "127.0.0.1"));
    var mock = order("MOCK");
    assertTrue(
        payments.link(oid(mock), user, "127.0.0.1").get("url").toString().contains("mock=1"));
    assertThrows(Problem.class, () -> disabled.mock(oid(mock), user, true));
    payments.mock(oid(mock), user, true);
    assertThrows(Problem.class, () -> payments.link(oid(mock), user, "127.0.0.1"));
    db.exec("update payments set amount=1000 where order_id=?", oid(online));
    assertThrows(Problem.class, () -> payments.link(oid(online), user, "127.0.0.1"));
  }

  @Test
  void lateSuccessAfterCustomerCancellationIsRefundedOnce() {
    var o = order("MOCK");
    orders.transition(oid(o), user, false, "CANCELLED");
    orders.settle(payment(oid(o)), Db.number(o, "total"), true, "cancelled-paid");
    assertEquals("REFUND_REQUIRED", orders.detail(oid(o), user, false).get("payment_status"));
    assertEquals(0, reserved());
    orders.refund(oid(o), user);
    assertEquals("REFUNDED", orders.detail(oid(o), user, false).get("payment_status"));
    assertThrows(Problem.class, () -> orders.refund(oid(o), user));
  }

  @Test
  void checkoutRejectsDuplicateSkuInvalidKeyInvalidCouponAndForeignAddress() {
    assertThrows(Problem.class, () -> orders.checkout(user, "short", checkout(address, "COD")));
    assertThrows(
        Problem.class,
        () ->
            orders.checkout(
                user,
                UUID.randomUUID().toString(),
                new OrderService.Checkout(
                    address,
                    "COD",
                    "",
                    List.of(new OrderService.Line(SKU, 1), new OrderService.Line(SKU, 1)))));
    assertThrows(
        Problem.class,
        () ->
            orders.checkout(
                user,
                UUID.randomUUID().toString(),
                new OrderService.Checkout(
                    address, "COD", "DOESNOTEXIST", List.of(new OrderService.Line(SKU, 1)))));
    assertThrows(
        Problem.class,
        () ->
            orders.checkout(
                user, UUID.randomUUID().toString(), checkout(address(customer()), "COD")));
    assertEquals(0, reserved());
  }

  @Test
  void authRejectsExpiredTokensInvalidPasswordsAndAlreadyEnrolledMfa() throws Exception {
    assertThrows(Problem.class, () -> AuthService.passwordPolicy(null));
    assertThrows(Problem.class, () -> AuthService.passwordPolicy("short"));
    assertThrows(Problem.class, () -> AuthService.passwordPolicy("ế".repeat(30)));
    assertThrows(Problem.class, () -> auth.refresh(null));
    assertThrows(Problem.class, () -> auth.refresh("unknown"));
    String email = db.one("select email from accounts where id=?", user).get("email").toString();
    assertThrows(Problem.class, () -> auth.login(email, "wrong"));
    assertThrows(Problem.class, () -> auth.login("missing@example.test", "wrong"));
    auth.forgot("missing@example.test");
    auth.forgot(email);
    String expired = auth.createToken(user, "VERIFY", -1);
    assertThrows(Problem.class, () -> auth.verify(expired));
    String secret = auth.mfaSetup(user).get("secret").toString();
    String code = new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30);
    auth.mfaConfirm(user, code);
    assertThrows(Problem.class, () -> auth.mfaSetup(user));
    assertThrows(Problem.class, () -> auth.mfaConfirm(user, code));
  }

  @Test
  void googleDoesNotMergeMatchingEmailAndStillRequiresMfa() throws Exception {
    var identity =
        org.mockito.Mockito.mock(org.springframework.security.oauth2.core.oidc.user.OidcUser.class);
    org.mockito.Mockito.when(identity.getEmailVerified()).thenReturn(true);
    org.mockito.Mockito.when(identity.getSubject()).thenReturn("google-test-subject");
    org.mockito.Mockito.when(identity.getEmail())
        .thenReturn(db.one("select email from accounts where id=?", user).get("email").toString());
    var authentication =
        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            identity, null, List.of());
    var request = new org.springframework.mock.web.MockHttpServletRequest();
    var response = new org.springframework.mock.web.MockHttpServletResponse();
    oauth.onAuthenticationSuccess(request, response, authentication);
    assertTrue(response.getRedirectedUrl().contains("error=oauth-link-required"));
    assertEquals(0, Db.number(db.one("select count(*) total from oauth_accounts"), "total"));
    String secret = auth.mfaSetup(user).get("secret").toString();
    auth.mfaConfirm(
        user, new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30));
    request = new org.springframework.mock.web.MockHttpServletRequest();
    request.getSession().setAttribute("linkUser", user);
    response = new org.springframework.mock.web.MockHttpServletResponse();
    UUID secondUser = customer();
    org.mockito.Mockito.when(identity.getEmail())
        .thenReturn(db.one("select email from accounts where id=?", secondUser).get("email").toString());
    oauth.onAuthenticationSuccess(request, response, authentication);
    var linked = db.one(
    "select account_id from oauth_accounts where provider='google' and subject=?",
    identity.getSubject());
    assertEquals(user, Db.id(linked.get("account_id")));
    String code = response.getRedirectedUrl().split("#code=")[1];
    assertEquals(true, auth.oauthExchange(code).get("mfaRequired"));
    assertThrows(Problem.class, () -> auth.oauthExchange(code));
  }

  @Test
  void staffCannotAdministerBeforeMfaAndCatalogVersionIsChecked() throws Exception {
    db.exec("update accounts set role='STAFF' where id=?", user);
    String unenrolled = bearer(user);
    assertEquals(403, http("GET", "/api/v1/staff/products", unenrolled, null).statusCode());
    String secret = auth.mfaSetup(user).get("secret").toString();
    auth.mfaConfirm(
        user, new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30));
    String token = bearer(user);
    db.exec("update sessions set mfa_verified=true where account_id=?", user);
    assertEquals(200, http("GET", "/api/v1/staff/products", token, null).statusCode());
    assertEquals(403, http("GET", "/api/v1/admin/accounts", token, null).statusCode());
    String slug = "test-product-" + UUID.randomUUID();
    var input = new HashMap<String, Object>();
    input.put("slug", slug);
    input.put("name", "Test product");
    input.put("description", "Test");
    input.put("category", "Bàn phím");
    input.put("brand", "GearHub");
    input.put("imageUrl", "");
    input.put("active", true);
    input.put("version", 0);
    input.put(
        "skus",
        List.of(
            Map.of(
                "code",
                slug,
                "label",
                "Test variant",
                "price",
                100000,
                "stock",
                2,
                "active",
                true)));
    var created = http("POST", "/api/v1/staff/products", token, db.json(input));
    assertEquals(200, created.statusCode(), created.body());
    var data = db.object(created.body());
    String id = data.get("id").toString();
    var sku = (Map<?, ?>) ((List<?>) data.get("skus")).getFirst();
    input.put(
        "skus",
        List.of(
            Map.of(
                "id",
                sku.get("id"),
                "code",
                slug,
                "label",
                "Test variant",
                "price",
                120000,
                "stock",
                2,
                "active",
                true)));
    assertEquals(
        200, http("PUT", "/api/v1/staff/products/" + id, token, db.json(input)).statusCode());
    assertEquals(
        409, http("PUT", "/api/v1/staff/products/" + id, token, db.json(input)).statusCode());
    db.exec("delete from outbox where product_id=?", UUID.fromString(id));
    db.exec("delete from skus where product_id=?", UUID.fromString(id));
    db.exec("delete from products where id=?", UUID.fromString(id));
  }

  @Test
  void emailVerificationAndPasswordResetAreOneTimeAndRevokeSessions() {
    String email = "register-" + UUID.randomUUID() + "@example.test";
    auth.register(email, "Learner", "LearningGearHub!2026");
    assertThrows(Problem.class, () -> auth.login(email, "LearningGearHub!2026"));
    UUID uid = Db.id(db.one("select id from accounts where email=?", email).get("id"));
    String verify = auth.createToken(uid, "VERIFY", 5);
    auth.verify(verify);
    assertThrows(Problem.class, () -> auth.verify(verify));
    var session = auth.login(email, "LearningGearHub!2026");
    String reset = auth.createToken(uid, "RESET", 5);
    auth.reset(reset, "A-new-password!2026");
    assertThrows(Problem.class, () -> auth.refresh(session.get("refreshToken").toString()));
    assertThrows(Problem.class, () -> auth.reset(reset, "A-new-password!2026"));
    assertNotNull(auth.login(email, "A-new-password!2026").get("accessToken"));
  }

  @Test
  void belowMinimumDoesNotUseCoupon() {
    String code = UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
    long price = Db.number(db.one("select price from skus where id=?", SKU), "price");
    db.exec(
        "insert into coupons(code,kind,value,minimum,max_uses,expires_at) "
            + "values(?,'FIXED',10000,?,1,now()+interval '1 hour')",
        code,
        price + 1);
    var input =
        new OrderService.Checkout(address, "COD", code, List.of(new OrderService.Line(SKU, 1)));

    // TODO 1: Dùng assertThrows để kiểm tra checkout với input này báo lỗi Problem.
    assertThrows(Problem.class, () -> orders.checkout(user, UUID.randomUUID().toString(), input));

    long used = Db.number(db.one("select used from coupons where code=?", code), "used");
    // TODO 2: Thay dòng fail bên dưới bằng assertEquals để kiểm tra số lượt đã dùng.
    assertEquals(0, used);
  }

  @Test
  void couponMinimumAndLastUseAreEnforced() {
    db.exec(
        "insert into coupons(code,kind,value,minimum,max_uses,expires_at) values('ONEUSE','FIXED',100000,1000000,1,now()+interval '1 hour') on conflict(code) do update set used=0,max_uses=1");
    var input =
        new OrderService.Checkout(address, "COD", "ONEUSE", List.of(new OrderService.Line(SKU, 1)));
    var first = orders.checkout(user, UUID.randomUUID().toString(), input);
    assertEquals(100000, Db.number(first, "discount"));
    assertThrows(Problem.class, () -> orders.checkout(user, UUID.randomUUID().toString(), input));
  }
}
