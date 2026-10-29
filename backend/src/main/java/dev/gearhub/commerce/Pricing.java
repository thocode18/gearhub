package dev.gearhub.commerce;

import dev.gearhub.common.Problem;

/** All amounts are integer VND; callers supply trusted database prices. */
public final class Pricing {
  private Pricing() {}

  public static long discount(long subtotal, String kind, long value) {
    if (subtotal < 0 || value < 0) throw Problem.invalid("Số tiền không hợp lệ.");
    return Math.min(
        subtotal,
        switch (kind) {
          case "PERCENT" -> Math.multiplyExact(subtotal, Math.min(value, 100)) / 100;
          case "FIXED" -> value;
          default -> throw Problem.invalid("Loại giảm giá không hợp lệ.");
        });
  }

  public static boolean canTransition(String from, String to) {
    return switch (from) {
      case "PLACED" -> to.equals("CONFIRMED") || to.equals("CANCELLED");
      case "CONFIRMED" -> to.equals("SHIPPING") || to.equals("CANCELLED");
      case "SHIPPING" -> to.equals("DELIVERED");
      default -> false;
    };
  }
}
