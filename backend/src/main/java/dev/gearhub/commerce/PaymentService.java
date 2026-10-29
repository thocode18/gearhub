package dev.gearhub.commerce;

import dev.gearhub.common.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
  private final Db db;
  private final OrderService orders;
  private final String merchant, secret, url, publicUrl;
  private final boolean mock;

  public PaymentService(
      Db db,
      OrderService orders,
      @Value("${gearhub.vnpay.merchant}") String merchant,
      @Value("${gearhub.vnpay.secret}") String secret,
      @Value("${gearhub.vnpay.url}") String url,
      @Value("${gearhub.public-url}") String publicUrl,
      @Value("${gearhub.mock-payments}") boolean mock) {
    this.db = db;
    this.orders = orders;
    this.merchant = merchant;
    this.secret = secret;
    this.url = url;
    this.publicUrl = publicUrl;
    this.mock = mock;
  }

  public Map<String, Object> link(UUID oid, UUID uid, String ip) {
    var order = orders.detail(oid, uid, false);
    if (!"PENDING_PAYMENT".equals(order.get("status")))
      throw Problem.invalid("Đơn không chờ thanh toán.");
    var pay = db.one("select * from payments where order_id=?", oid);
    if ("MOCK".equals(pay.get("provider")) && mock)
      return Map.of("url", publicUrl + "/orders/" + oid + "?mock=1");
    if (!"VNPAY".equals(pay.get("provider")) || merchant.isBlank() || secret.isBlank())
      throw new Problem(503, "PAYMENT_UNCONFIGURED", "Chưa cấu hình tài khoản VNPAY sandbox.");
    if (Db.number(pay, "amount") < 5000) throw Problem.invalid("VNPAY yêu cầu tối thiểu 5.000đ.");
    var params = new TreeMap<String, String>();
    var fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneId.of("Asia/Ho_Chi_Minh"));
    params.put("vnp_Version", "2.1.0");
    params.put("vnp_Command", "pay");
    params.put("vnp_TmnCode", merchant);
    params.put("vnp_Amount", Long.toString(Math.multiplyExact(Db.number(pay, "amount"), 100)));
    params.put("vnp_CurrCode", "VND");
    params.put("vnp_TxnRef", pay.get("id").toString());
    params.put("vnp_OrderInfo", "Thanh toan GearHub " + oid);
    params.put("vnp_OrderType", "other");
    params.put("vnp_Locale", "vn");
    params.put("vnp_ReturnUrl", publicUrl + "/payment-return?order=" + oid);
    params.put("vnp_IpAddr", ip);
    params.put("vnp_CreateDate", fmt.format(Instant.now()));
    params.put("vnp_ExpireDate", fmt.format(Instant.parse(order.get("expires_at").toString())));
    String query = canonical(params);
    return Map.of("url", url + "?" + query + "&vnp_SecureHash=" + sign(secret, query));
  }

  public void mock(UUID oid, UUID uid, boolean success) {
    if (!mock) throw new Problem(404, "NOT_FOUND", "Không tìm thấy.");
    orders.detail(oid, uid, false);
    var pay = db.one("select * from payments where order_id=? and provider='MOCK'", oid);
    orders.settle(Db.id(pay.get("id")), Db.number(pay, "amount"), success, "mock-" + pay.get("id"));
  }

  public Map<String, String> ipn(Map<String, String> request) {
    if (secret.isBlank()) return response("99", "Not configured");
    var params = new TreeMap<String, String>(request);
    String signature = params.remove("vnp_SecureHash");
    params.remove("vnp_SecureHashType");
    if (signature == null
        || !MessageDigest.isEqual(
            sign(secret, canonical(params)).getBytes(StandardCharsets.US_ASCII),
            signature.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII)))
      return response("97", "Invalid signature");
    if (!merchant.equals(params.get("vnp_TmnCode"))) return response("97", "Invalid merchant");
    try {
      UUID pid = UUID.fromString(params.get("vnp_TxnRef"));
      var pay = db.find("select * from payments where id=? and provider='VNPAY'", pid);
      if (pay.isEmpty()) return response("01", "Order not found");
      long cents = Long.parseLong(params.get("vnp_Amount"));
      if (cents != Math.multiplyExact(Db.number(pay.get(), "amount"), 100))
        return response("04", "Invalid amount");
      if ("PAID".equals(pay.get().get("status"))) return response("02", "Already confirmed");
      boolean success =
          "00".equals(params.get("vnp_ResponseCode"))
              && "00".equals(params.get("vnp_TransactionStatus"));
      orders.settle(pid, cents / 100, success, "vnpay-" + params.get("vnp_TransactionNo"));
      return response("00", "Confirm success");
    } catch (IllegalArgumentException e) {
      return response("01", "Invalid order");
    }
  }

  static Map<String, String> response(String code, String message) {
    return Map.of("RspCode", code, "Message", message);
  }

  public static String canonical(Map<String, String> fields) {
    return new TreeMap<>(fields)
        .entrySet().stream()
            .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
            .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
            .collect(java.util.stream.Collectors.joining("&"));
  }

  private static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.US_ASCII);
  }

  public static String sign(String secret, String data) {
    try {
      Mac mac = Mac.getInstance("HmacSHA512");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
      return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
