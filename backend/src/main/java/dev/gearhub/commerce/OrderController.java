package dev.gearhub.commerce;

import dev.gearhub.auth.Actor;
import dev.gearhub.common.Db;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
  private final OrderService orders;
  private final Db db;

  public OrderController(OrderService orders, Db db) {
    this.orders = orders;
    this.db = db;
  }

  public record State(@NotBlank String status) {}

  @PostMapping("/orders")
  Object checkout(
      @RequestHeader("Idempotency-Key") String key,
      @Valid @RequestBody OrderService.Checkout input) {
    return orders.checkout(Actor.current().id(), key, input);
  }

  @GetMapping("/orders")
  Object list(@RequestParam(defaultValue = "0") int page) {
    return db.rows(
        "select id,status,payment_status,payment_method,total,created_at from orders where account_id=? order by created_at desc limit 20 offset ?",
        Actor.current().id(),
        Math.max(0, page) * 20L);
  }

  @GetMapping("/orders/{id}")
  Object detail(@PathVariable UUID id) {
    return orders.detail(id, Actor.current().id(), false);
  }

  @PostMapping("/orders/{id}/cancel")
  void cancel(@PathVariable UUID id) {
    orders.transition(id, Actor.current().id(), false, "CANCELLED");
  }

  @GetMapping("/staff/orders")
  Object staffList(@RequestParam(defaultValue = "0") int page) {
    return db.rows(
        "select o.*,a.email from orders o join accounts a on a.id=o.account_id order by o.created_at desc limit 30 offset ?",
        Math.max(0, page) * 30L);
  }

  @GetMapping("/staff/orders/{id}")
  Object staffDetail(@PathVariable UUID id) {
    return orders.detail(id, Actor.current().id(), true);
  }

  @PatchMapping("/staff/orders/{id}")
  void transition(@PathVariable UUID id, @Valid @RequestBody State input) {
    orders.transition(id, Actor.current().id(), true, input.status());
  }

  @PostMapping("/staff/orders/{id}/refund")
  void refund(@PathVariable UUID id) {
    orders.refund(id, Actor.current().id());
  }
}
