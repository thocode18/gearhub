package dev.gearhub.commerce;

import dev.gearhub.auth.Crypto;
import dev.gearhub.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OrderService {
  private final Db db;
  private final TransactionTemplate tx;
  private final long defaultShipping;
  private final boolean mock;

  public OrderService(
      Db db,
      TransactionTemplate tx,
      @Value("${gearhub.shipping-fee}") long shipping,
      @Value("${gearhub.mock-payments}") boolean mock) {
    this.db = db;
    this.tx = tx;
    this.defaultShipping = shipping;
    this.mock = mock;
  }

  public record Line(@NotNull UUID skuId, @Min(1) @Max(99) int quantity) {}

  public record Checkout(
      @NotNull UUID addressId,
      @Pattern(regexp = "COD|MOCK|VNPAY") @NotNull String method,
      @Size(max = 40) String coupon,
      @NotEmpty @Size(max = 50) List<@Valid Line> items) {}

  public Map<String, Object> checkout(UUID uid, String key, Checkout input) {
    if (key == null || !key.matches("[a-zA-Z0-9_-]{16,100}"))
      throw Problem.invalid("Idempotency-Key cần 16–100 ký tự chữ/số, _ hoặc -.");
    if (input.method().equals("MOCK") && !mock)
      throw Problem.invalid("Thanh toán giả lập đang tắt.");
    var lines = input.items().stream().sorted(Comparator.comparing(Line::skuId)).toList();
    if (lines.stream().map(Line::skuId).distinct().count() != lines.size())
      throw Problem.invalid("SKU bị lặp.");
    String coupon = input.coupon() == null ? "" : input.coupon().trim().toUpperCase(Locale.ROOT);
    String hash =
        Crypto.hash(db.json(new Checkout(input.addressId(), input.method(), coupon, lines)));
    return tx.execute(
        t -> {
          // Serialize checkouts for one customer; the unique key is also enforced by PostgreSQL.
          db.one("select id from accounts where id=? for update", uid);
          var existing =
              db.find(
                  "select id,request_hash from orders where account_id=? and idempotency_key=?",
                  uid,
                  key);
          if (existing.isPresent()) {
            if (!hash.equals(existing.get().get("request_hash")))
              throw new Problem(409, "KEY_REUSED", "Khóa đã được dùng cho nội dung khác.");
            return detail(Db.id(existing.get().get("id")), uid, false);
          }
          var address =
              db.one(
                  "select recipient,phone,line from addresses where id=? and account_id=?",
                  input.addressId(),
                  uid);
          Map<String, Object> promo = null;
          if (!coupon.isEmpty())
            promo =
                db.find(
                        "select * from coupons where code=? and active and expires_at>now() and used<max_uses for update",
                        coupon)
                    .orElseThrow(
                        () -> Problem.invalid("Mã giảm giá không hợp lệ hoặc đã hết lượt."));
          var snapshots = new ArrayList<Map<String, Object>>();
          long subtotal = 0;
          for (var line : lines) {
            var sku =
                db.one(
                    "select s.*,p.name,p.active product_active from skus s join products p on p.id=s.product_id where s.id=? for update of s",
                    line.skuId());
            if (!Boolean.TRUE.equals(sku.get("active"))
                || !Boolean.TRUE.equals(sku.get("product_active"))
                || Db.number(sku, "stock") - Db.number(sku, "reserved") < line.quantity())
              throw new Problem(409, "OUT_OF_STOCK", "Không đủ tồn kho: " + sku.get("name"));
            subtotal =
                Math.addExact(
                    subtotal, Math.multiplyExact(Db.number(sku, "price"), line.quantity()));
            snapshots.add(sku);
          }
          long discount = 0;
          if (promo != null) {
            if (subtotal < Db.number(promo, "minimum"))
              throw Problem.invalid("Đơn chưa đạt giá trị tối thiểu của mã giảm giá.");
            discount =
                Pricing.discount(subtotal, promo.get("kind").toString(), Db.number(promo, "value"));
            db.exec("update coupons set used=used+1 where code=?", coupon);
          }
          long shipping =
              db.find("select value from settings where key='shipping_fee'")
                  .map(v -> Long.parseLong(v.get("value").toString()))
                  .orElse(defaultShipping);
          long total = Math.addExact(subtotal - discount, shipping);
          boolean cod = input.method().equals("COD");
          UUID oid = UUID.randomUUID();
          db.exec(
              "insert into orders(id,account_id,idempotency_key,request_hash,status,payment_status,payment_method,subtotal,discount,shipping,total,address,coupon,expires_at) values(?,?,?,?,?,?,?,?,?,?,?,?::jsonb,?,?)",
              oid,
              uid,
              key,
              hash,
              cod ? "PLACED" : "PENDING_PAYMENT",
              cod ? "UNPAID" : "PENDING",
              input.method(),
              subtotal,
              discount,
              shipping,
              total,
              db.json(address),
              coupon,
              cod ? null : java.sql.Timestamp.from(Instant.now().plusSeconds(900)));
          for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            var sku = snapshots.get(i);
            db.exec(
                "update skus set reserved=reserved+? where id=?", line.quantity(), line.skuId());
            db.exec(
                "insert into order_items(order_id,sku_id,product_name,sku_label,unit_price,quantity) values(?,?,?,?,?,?)",
                oid,
                line.skuId(),
                sku.get("name"),
                sku.get("label"),
                sku.get("price"),
                line.quantity());
            db.exec("insert into outbox(product_id) values(?)", Db.id(sku.get("product_id")));
            db.exec(
                "delete from cart_items where account_id=? and sku_id=? and quantity=?",
                uid,
                line.skuId(),
                line.quantity());
          }
          if (!cod)
            db.exec(
                "insert into payments(id,order_id,provider,status,amount) values(?,?,?,'PENDING',?)",
                UUID.randomUUID(),
                oid,
                input.method(),
                total);
          notifyOrder(oid, uid, "Đã tạo đơn hàng " + oid.toString().substring(0, 8));
          return detail(oid, uid, false);
        });
  }

  public Map<String, Object> detail(UUID oid, UUID uid, boolean staff) {
    var order = db.one("select * from orders where id=? and (? or account_id=?)", oid, staff, uid);
    order.put("items", db.rows("select * from order_items where order_id=? order by sku_id", oid));
    order.put(
        "payment",
        db.find("select id,provider,status,amount from payments where order_id=?", oid)
            .orElse(null));
    return order;
  }

  public void transition(UUID oid, UUID uid, boolean staff, String target) {
    tx.executeWithoutResult(
        t -> {
          var order =
              db.one(
                  "select * from orders where id=? and (? or account_id=?) for update",
                  oid,
                  staff,
                  uid);
          String from = order.get("status").toString();
          if (from.equals(target)) return;
          boolean pendingCancel = from.equals("PENDING_PAYMENT") && target.equals("CANCELLED");
          if (!Pricing.canTransition(from, target) && !pendingCancel)
            throw new Problem(409, "INVALID_STATE", "Không thể đổi trạng thái đơn này.");
          if (!staff
              && (!target.equals("CANCELLED")
                  || !(from.equals("PLACED") || from.equals("PENDING_PAYMENT"))))
            throw Problem.denied();
          if (target.equals("CANCELLED") || target.equals("DELIVERED"))
            release(oid, target.equals("DELIVERED"));
          db.exec(
              "update orders set status=?,payment_status=case when ?='CANCELLED' and payment_status='PAID' then 'REFUND_REQUIRED' when ?='DELIVERED' and payment_method='COD' then 'PAID' else payment_status end where id=?",
              target,
              target,
              target,
              oid);
          db.exec(
              "insert into audit_log(actor_id,action,target) values(?,?,?)",
              uid,
              "ORDER_" + target,
              oid.toString());
          notifyOrder(oid, Db.id(order.get("account_id")), "Trạng thái đơn: " + target);
        });
  }

  /** payment callbacks and expiration both lock the order before its payment/inventory. */
  public void settle(UUID paymentId, long amount, boolean success, String reference) {
    tx.executeWithoutResult(
        t -> {
          var ref = db.one("select order_id from payments where id=?", paymentId);
          UUID oid = Db.id(ref.get("order_id"));
          var order = db.one("select * from orders where id=? for update", oid);
          var payment = db.one("select * from payments where id=? for update", paymentId);
          if (amount != Db.number(payment, "amount"))
            throw new Problem(400, "AMOUNT_MISMATCH", "Sai số tiền thanh toán.");
          if ("PAID".equals(payment.get("status"))) return;
          if ("PENDING_PAYMENT".equals(order.get("status")) && expired(order)) {
            expire(order);
            order.put("status", "EXPIRED");
          }
          boolean pending = "PENDING_PAYMENT".equals(order.get("status"));
          if (success) {
            db.exec(
                "update payments set status='PAID',provider_reference=? where id=?",
                reference,
                paymentId);
            db.exec(
                "update orders set status=?,payment_status=? where id=?",
                pending ? "PLACED" : order.get("status"),
                pending ? "PAID" : "REFUND_REQUIRED",
                oid);
            notifyOrder(
                oid,
                Db.id(order.get("account_id")),
                pending
                    ? "Đã nhận thanh toán."
                    : "Thanh toán đến sau khi đơn đóng; đang chờ hoàn tiền.");
          } else if ("PENDING".equals(payment.get("status"))) {
            db.exec("update payments set status='FAILED' where id=?", paymentId);
            if (pending) {
              release(oid, false);
              db.exec(
                  "update orders set status='CANCELLED',payment_status='FAILED' where id=?", oid);
              notifyOrder(oid, Db.id(order.get("account_id")), "Thanh toán thất bại; đã hủy đơn.");
            }
          }
        });
  }

  public void refund(UUID oid, UUID actor) {
    tx.executeWithoutResult(
        t -> {
          var order = db.one("select * from orders where id=? for update", oid);
          if (!"REFUND_REQUIRED".equals(order.get("payment_status")))
            throw Problem.invalid("Đơn không chờ hoàn tiền.");
          db.exec("update orders set payment_status='REFUNDED' where id=?", oid);
          db.exec(
              "insert into audit_log(actor_id,action,target) values(?,'REFUND_SIMULATED',?)",
              actor,
              oid.toString());
          notifyOrder(oid, Db.id(order.get("account_id")), "Đã ghi nhận hoàn tiền mô phỏng.");
        });
  }

  private boolean expired(Map<String, Object> order) {
    return order.get("expires_at") != null
        && Instant.parse(order.get("expires_at").toString()).isBefore(Instant.now());
  }

  private void expire(Map<String, Object> order) {
    UUID oid = Db.id(order.get("id"));
    release(oid, false);
    db.exec("update orders set status='EXPIRED',payment_status='EXPIRED' where id=?", oid);
    notifyOrder(
        oid, Db.id(order.get("account_id")), "Đơn hết hạn thanh toán; đã giải phóng tồn kho.");
  }

  private void release(UUID oid, boolean sold) {
    for (var item :
        db.rows(
            "select i.sku_id,i.quantity,s.product_id from order_items i join skus s on s.id=i.sku_id where i.order_id=? order by s.id for update of s",
            oid)) {
      int q = ((Number) item.get("quantity")).intValue();
      db.exec(
          "update skus set reserved=reserved-?,stock=stock-? where id=?",
          q,
          sold ? q : 0,
          Db.id(item.get("sku_id")));
      db.exec("insert into outbox(product_id) values(?)", Db.id(item.get("product_id")));
    }
  }

  public void notifyOrder(UUID oid, UUID uid, String message) {
    db.exec(
        "insert into notifications(account_id,message,order_id) select id,?,? from accounts where enabled and (id=? or role in ('STAFF','ADMIN'))",
        message,
        oid,
        uid);
  }

  @Scheduled(fixedDelay = 30000)
  public void expireOrders() {
    tx.executeWithoutResult(
        t -> {
          for (var row :
              db.rows(
                  "select * from orders where status='PENDING_PAYMENT' and expires_at<now() order by id limit 100 for update skip locked"))
            expire(row);
        });
  }
}
