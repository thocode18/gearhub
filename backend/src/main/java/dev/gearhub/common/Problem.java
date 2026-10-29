package dev.gearhub.common;

public class Problem extends RuntimeException {
  public final int status;
  public final String code;

  public Problem(int status, String code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  public static Problem invalid(String message) {
    return new Problem(400, "INVALID_REQUEST", message);
  }

  public static Problem denied() {
    return new Problem(403, "FORBIDDEN", "Bạn không có quyền thực hiện thao tác này.");
  }
}
