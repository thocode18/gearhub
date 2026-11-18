package dev.gearhub.commerce;

import static org.junit.jupiter.api.Assertions.*;

import dev.gearhub.common.Problem;
import org.junit.jupiter.api.Test;

class PricingTest {
  @Test
  void cancellationsAndInvalidInitialState() {
    assertTrue(Pricing.canTransition("PLACED", "CANCELLED"));
    assertTrue(Pricing.canTransition("PLACED", "CONFIRMED"));
    assertTrue(Pricing.canTransition("CONFIRMED", "CANCELLED"));
    assertFalse(Pricing.canTransition("UNKNOWN", "PLACED"));
    assertFalse(Pricing.canTransition("CONFIRMED", "DELIVERED"));
    assertEquals(0, Pricing.discount(0, "PERCENT", 10));
    assertThrows(Problem.class, () -> Pricing.discount(100, "FIXED", -1));
  }

  @Test
  void percentageRoundsDown() {
    assertEquals(10000, Pricing.discount(100009, "PERCENT", 10));
  }

  @Test
  void discountCannotExceedSubtotal() {
    assertEquals(50000, Pricing.discount(50000, "FIXED", 100000));
  }

   @Test
  void discountLessThanSubtotal() {
    assertEquals(100000, Pricing.discount(1000000, "FIXED", 100000));
  }

  @Test
  void rejectsInvalidMoney() {
    assertThrows(Problem.class, () -> Pricing.discount(-1, "FIXED", 100));
    assertThrows(Problem.class, () -> Pricing.discount(100, "UNKNOWN", 10));
  }

  @Test
  void cannotSkipShippingOrCancelDeliveredOrder() {
    assertFalse(Pricing.canTransition("PLACED", "DELIVERED"));
    assertFalse(Pricing.canTransition("DELIVERED", "CANCELLED"));
    assertFalse(Pricing.canTransition("SHIPPING", "CANCELLED"));
    assertTrue(Pricing.canTransition("CONFIRMED", "SHIPPING"));
    assertTrue(Pricing.canTransition("SHIPPING", "DELIVERED"));
  }

  @Test
  void signatureIgnoresFieldInsertionOrder() {
    var a = new java.util.LinkedHashMap<String, String>();
    a.put("vnp_TxnRef", "ref-1");
    a.put("vnp_Amount", "100000");
    var b = new java.util.LinkedHashMap<String, String>();
    b.put("vnp_Amount", "100000");
    b.put("vnp_TxnRef", "ref-1");
    assertEquals(
        PaymentService.sign("secret", PaymentService.canonical(a)),
        PaymentService.sign("secret", PaymentService.canonical(b)));
    assertNotEquals(
        PaymentService.sign("secret", PaymentService.canonical(a)),
        PaymentService.sign("other", PaymentService.canonical(a)));
  }
}
