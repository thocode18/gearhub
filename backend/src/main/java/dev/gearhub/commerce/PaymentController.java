package dev.gearhub.commerce;

import dev.gearhub.auth.Actor;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
  private final PaymentService payments;

  public PaymentController(PaymentService payments) {
    this.payments = payments;
  }

  public record Result(boolean success) {}

  @PostMapping("/{order}/link")
  Object link(@PathVariable UUID order, HttpServletRequest request) {
    return payments.link(order, Actor.current().id(), request.getRemoteAddr());
  }

  @PostMapping("/{order}/mock")
  void mock(@PathVariable UUID order, @RequestBody Result input) {
    payments.mock(order, Actor.current().id(), input.success());
  }

  @GetMapping("/vnpay/ipn")
  Object ipn(@RequestParam Map<String, String> params) {
    return payments.ipn(params);
  }
}
