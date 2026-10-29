package dev.gearhub.auth;

import dev.gearhub.common.Problem;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

public record Actor(UUID id, String email, String role, UUID sessionId) {
  public static Actor current() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof Actor actor))
      throw new Problem(401, "UNAUTHORIZED", "Vui lòng đăng nhập.");
    return actor;
  }

  public boolean staff() {
    return role.equals("ADMIN") || role.equals("STAFF");
  }
}
