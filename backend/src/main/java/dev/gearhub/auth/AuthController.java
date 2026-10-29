package dev.gearhub.auth;

import dev.gearhub.common.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService auth;
  private final boolean secure;
  private final Map<String, List<Long>> attempts = new ConcurrentHashMap<>();

  public AuthController(AuthService auth, @Value("${gearhub.secure-cookie}") boolean secure) {
    this.auth = auth;
    this.secure = secure;
  }

  record Register(
      @Email @NotBlank @Size(max = 254) String email,
      @NotBlank @Size(max = 100) String name,
      @NotBlank @Size(max = 72) String password) {}

  record Login(@Email @NotBlank String email, @NotBlank @Size(max = 72) String password) {}

  record EmailInput(@Email @NotBlank String email) {}

  record Token(@NotBlank @Size(max = 200) String token) {}

  record Reset(@NotBlank String token, @NotBlank @Size(max = 72) String password) {}

  record Code(@NotBlank @Size(max = 50) String code) {}

  record Challenge(@NotBlank String challenge, @NotBlank @Size(max = 50) String code) {}

  @GetMapping("/csrf")
  Map<String, String> csrf(CsrfToken token) {
    return Map.of("token", token.getToken());
  }

  @PostMapping("/register")
  Map<String, String> register(@Valid @RequestBody Register body, HttpServletRequest req) {
    limit(req);
    auth.register(body.email, body.name, body.password);
    return Map.of("message", "Đã gửi email xác minh.");
  }

  @PostMapping("/login")
  Map<String, Object> login(
      @Valid @RequestBody Login body, HttpServletRequest req, HttpServletResponse res) {
    limit(req);
    return response(auth.login(body.email, body.password), res);
  }

  @PostMapping("/verify")
  Map<String, String> verify(@Valid @RequestBody Token body) {
    auth.verify(body.token);
    return Map.of("message", "Email đã được xác minh.");
  }

  @PostMapping("/forgot-password")
  Map<String, String> forgot(@Valid @RequestBody EmailInput body, HttpServletRequest req) {
    limit(req);
    auth.forgot(body.email);
    return Map.of("message", "Nếu tài khoản tồn tại, email khôi phục đã được gửi.");
  }

  @PostMapping("/reset-password")
  Map<String, String> reset(@Valid @RequestBody Reset body, HttpServletRequest req) {
    limit(req);
    auth.reset(body.token, body.password);
    return Map.of("message", "Đã đổi mật khẩu. Vui lòng đăng nhập lại.");
  }

  @PostMapping("/refresh")
  Map<String, Object> refresh(
      @CookieValue(name = "gh_refresh", required = false) String refresh, HttpServletResponse res) {
    return response(auth.refresh(refresh), res);
  }

  @PostMapping("/logout")
  void logout(HttpServletResponse res) {
    var actor = Actor.current();
    auth.revoke(actor.id(), actor.sessionId());
    cookie(res, "", Duration.ZERO);
  }

  @GetMapping("/me")
  Map<String, Object> me() {
    return auth.user(Actor.current().id());
  }

  @GetMapping("/sessions")
  List<Map<String, Object>> sessions() {
    return auth.sessions(Actor.current().id());
  }

  @DeleteMapping("/sessions/{id}")
  void revoke(@PathVariable UUID id) {
    auth.revoke(Actor.current().id(), id);
  }

  @PostMapping("/mfa/setup")
  Map<String, Object> setup() {
    return auth.mfaSetup(Actor.current().id());
  }

  @PostMapping("/mfa/confirm")
  Map<String, Object> confirm(@Valid @RequestBody Code body, HttpServletRequest req) {
    limit(req);
    var actor = Actor.current();
    var result = auth.mfaConfirm(actor.id(), body.code);
    auth.markMfaSession(actor.id(), actor.sessionId());
    return result;
  }

  @PostMapping("/mfa/challenge")
  Map<String, Object> challenge(
      @Valid @RequestBody Challenge body, HttpServletRequest req, HttpServletResponse res) {
    limit(req);
    return response(auth.mfaChallenge(body.challenge, body.code), res);
  }

  @PostMapping("/oauth/exchange")
  Map<String, Object> exchange(
      @Valid @RequestBody Code body, HttpServletRequest req, HttpServletResponse res) {
    limit(req);
    return response(auth.oauthExchange(body.code), res);
  }

  @PostMapping("/oauth/link")
  Map<String, String> link(HttpServletRequest req) {
    req.getSession(true).setAttribute("linkUser", Actor.current().id());
    return Map.of("url", "/oauth2/authorization/google");
  }

  private Map<String, Object> response(Map<String, Object> original, HttpServletResponse res) {
    var result = new LinkedHashMap<>(original);
    Object refresh = result.remove("refreshToken");
    if (refresh != null) cookie(res, refresh.toString(), Duration.ofDays(7));
    return result;
  }

  private void cookie(HttpServletResponse res, String value, Duration age) {
    res.addHeader(
        HttpHeaders.SET_COOKIE,
        ResponseCookie.from("gh_refresh", value)
            .path("/api/v1/auth")
            .httpOnly(true)
            .secure(secure)
            .sameSite("Lax")
            .maxAge(age)
            .build()
            .toString());
  }

  private void limit(HttpServletRequest req) {
    long now = System.currentTimeMillis();
    if (attempts.size() > 10000)
      attempts
          .entrySet()
          .removeIf(
              e -> {
                var values = e.getValue();
                synchronized (values) {
                  return values.isEmpty() || values.getLast() < now - 60000;
                }
              });
    var times =
        attempts.computeIfAbsent(
            req.getRemoteAddr(), x -> Collections.synchronizedList(new ArrayList<>()));
    synchronized (times) {
      times.removeIf(t -> t < now - 60000);
      if (times.size() >= 15) throw new Problem(429, "RATE_LIMIT", "Thử lại sau một phút.");
      times.add(now);
    }
  }
}
