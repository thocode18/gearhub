package dev.gearhub.admin;

import dev.gearhub.auth.*;
import dev.gearhub.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AdminController {
  private final Db db;
  private final PasswordEncoder passwords;

  public AdminController(Db db, PasswordEncoder passwords) {
    this.db = db;
    this.passwords = passwords;
  }

  public record Staff(
      @Email @NotBlank String email,
      @NotBlank @Size(max = 100) String name,
      @NotBlank String password,
      @Pattern(regexp = "STAFF|ADMIN") @NotNull String role) {}

  public record Permissions(
      @Pattern(regexp = "CUSTOMER|STAFF|ADMIN") @NotNull String role, boolean enabled) {}

  public record Setting(@Min(0) @Max(10000000) long shippingFee) {}

  public record Coupon(
      @Pattern(regexp = "[A-Z0-9_-]{3,40}") @NotNull String code,
      @Pattern(regexp = "FIXED|PERCENT") @NotNull String kind,
      @Min(1) long value,
      @Min(0) long minimum,
      @Min(1) int maxUses,
      @NotNull Instant expiresAt,
      boolean active) {}

  @GetMapping("/admin/accounts")
  Object accounts() {
    return db.rows(
        "select id,email,name,role,enabled,mfa_enabled,created_at from accounts order by created_at desc limit 200");
  }

  @PostMapping("/admin/accounts")
  @Transactional
  Object create(@Valid @RequestBody Staff input) {
    AuthService.passwordPolicy(input.password());
    UUID id = UUID.randomUUID();
    db.exec(
        "insert into accounts(id,email,name,password_hash,role,verified) values(?,?,?,?,?,true)",
        id,
        input.email().trim().toLowerCase(Locale.ROOT),
        input.name(),
        passwords.encode(input.password()),
        input.role());
    audit("ACCOUNT_CREATE", id.toString());
    return Map.of("id", id);
  }

  @PatchMapping("/admin/accounts/{id}")
  @Transactional
  void permissions(@PathVariable UUID id, @Valid @RequestBody Permissions input) {
    if (id.equals(Actor.current().id()))
      throw Problem.invalid("Không thể tự đổi quyền hoặc khóa tài khoản đang dùng.");
    db.exec("update accounts set role=?,enabled=? where id=?", input.role(), input.enabled(), id);
    db.exec("update sessions set revoked=true where account_id=?", id);
    audit("ACCOUNT_PERMISSIONS", id.toString());
  }

  @GetMapping("/admin/audit")
  Object audit() {
    return db.rows(
        "select l.*,a.email actor_email from audit_log l left join accounts a on a.id=l.actor_id order by l.id desc limit 200");
  }

  @GetMapping("/admin/settings")
  Object settings() {
    return db.rows("select * from settings");
  }

  @PutMapping("/admin/settings")
  @Transactional
  void settings(@Valid @RequestBody Setting input) {
    db.exec(
        "insert into settings(key,value) values('shipping_fee',?) on conflict(key) do update set value=excluded.value",
        Long.toString(input.shippingFee()));
    audit("SETTINGS_UPDATE", "shipping_fee");
  }

  @GetMapping("/staff/coupons")
  Object coupons() {
    return db.rows("select * from coupons order by expires_at desc");
  }

  @PostMapping("/staff/coupons")
  @Transactional
  void coupon(@Valid @RequestBody Coupon input) {
    if (input.kind().equals("PERCENT") && input.value() > 100)
      throw Problem.invalid("Phần trăm tối đa 100.");
    db.exec(
        "insert into coupons(code,kind,value,minimum,max_uses,expires_at,active) values(?,?,?,?,?,?,?) on conflict(code) do update set kind=excluded.kind,value=excluded.value,minimum=excluded.minimum,max_uses=excluded.max_uses,expires_at=excluded.expires_at,active=excluded.active",
        input.code(),
        input.kind(),
        input.value(),
        input.minimum(),
        input.maxUses(),
        java.sql.Timestamp.from(input.expiresAt()),
        input.active());
    audit("COUPON_SAVE", input.code());
  }

  private void audit(String action, String target) {
    db.exec(
        "insert into audit_log(actor_id,action,target) values(?,?,?)",
        Actor.current().id(),
        action,
        target);
  }
}
