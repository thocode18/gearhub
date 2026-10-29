package dev.gearhub.auth;

import dev.gearhub.common.*;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class AuthService {
  private final Db db;
  private final PasswordEncoder passwords;
  private final Tokens jwt;
  private final Crypto crypto;
  private final TransactionTemplate tx;
  private final JavaMailSender mail;
  private final String publicUrl, from;

  public AuthService(
      Db db,
      PasswordEncoder passwords,
      Tokens jwt,
      Crypto crypto,
      TransactionTemplate tx,
      JavaMailSender mail,
      @Value("${gearhub.public-url}") String publicUrl,
      @Value("${gearhub.from-email}") String from) {
    this.db = db;
    this.passwords = passwords;
    this.jwt = jwt;
    this.crypto = crypto;
    this.tx = tx;
    this.mail = mail;
    this.publicUrl = publicUrl;
    this.from = from;
  }

  public void register(String email, String name, String password) {
    email = email.trim().toLowerCase(Locale.ROOT);
    passwordPolicy(password);
    UUID id = UUID.randomUUID();
    String finalEmail = email;
    String token =
        tx.execute(
            s -> {
              db.exec(
                  "insert into accounts(id,email,name,password_hash,role) values(?,?,?,?, 'CUSTOMER')",
                  id,
                  finalEmail,
                  name.trim(),
                  passwords.encode(password));
              return createToken(id, "VERIFY", 24 * 60);
            });
    send(email, "Xác minh tài khoản GearHub", publicUrl + "/verify?token=" + token);
  }

  public void send(String email, String subject, String text) {
    var message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(email);
    message.setSubject(subject);
    message.setText(text);
    mail.send(message);
  }

  public void verify(String token) {
    tx.executeWithoutResult(
        s -> {
          var user = consume(token, "VERIFY");
          db.exec("update accounts set verified=true where id=?", user);
        });
  }

  public void forgot(String email) {
    db.find(
            "select id,email from accounts where email=? and enabled",
            email.trim().toLowerCase(Locale.ROOT))
        .ifPresent(
            u -> {
              String token = tx.execute(s -> createToken(Db.id(u.get("id")), "RESET", 20));
              send(
                  u.get("email").toString(),
                  "Đặt lại mật khẩu GearHub",
                  publicUrl + "/reset-password?token=" + token);
            });
  }

  public void reset(String token, String password) {
    passwordPolicy(password);
    tx.executeWithoutResult(
        s -> {
          UUID uid = consume(token, "RESET");
          db.exec(
              "update accounts set password_hash=? where id=?", passwords.encode(password), uid);
          db.exec("update sessions set revoked=true where account_id=?", uid);
          db.exec("delete from auth_tokens where account_id=? and purpose='RESET'", uid);
        });
  }

  public Map<String, Object> login(String email, String password) {
    var user =
        db.find(
            "select * from accounts where email=? and enabled",
            email.trim().toLowerCase(Locale.ROOT));
    if (user.isEmpty()
        || user.get().get("password_hash") == null
        || !passwords.matches(password, user.get().get("password_hash").toString()))
      throw new Problem(401, "BAD_CREDENTIALS", "Email hoặc mật khẩu không đúng.");
    if (!Boolean.TRUE.equals(user.get().get("verified")))
      throw new Problem(403, "EMAIL_UNVERIFIED", "Hãy xác minh email trước khi đăng nhập.");
    return completeLogin(user.get());
  }

  public Map<String, Object> completeLogin(Map<String, Object> user) {
    UUID uid = Db.id(user.get("id"));
    if (Boolean.TRUE.equals(user.get("mfa_enabled")))
      return Map.of("mfaRequired", true, "challenge", tx.execute(s -> createToken(uid, "MFA", 5)));
    return tx.execute(s -> newSession(uid));
  }

  private Map<String, Object> newSession(UUID uid) {
    UUID sid = UUID.randomUUID();
    db.exec(
        "insert into sessions(id,account_id,expires_at,mfa_verified) select ?,id,now()+interval '7 days',mfa_enabled from accounts where id=?",
        sid,
        uid);
    return tokens(uid, sid);
  }

  private Map<String, Object> tokens(UUID uid, UUID sid) {
    String refresh = Crypto.token();
    db.exec(
        "insert into refresh_tokens(hash,session_id,expires_at) select ?,id,expires_at from sessions where id=?",
        Crypto.hash(refresh),
        sid);
    var response = new LinkedHashMap<String, Object>();
    response.put("accessToken", jwt.issue(uid, sid));
    response.put("refreshToken", refresh);
    response.put("user", user(uid));
    return response;
  }

  public Map<String, Object> refresh(String token) {
    if (token == null) throw new Problem(401, "NO_REFRESH", "Vui lòng đăng nhập lại.");
    // Commit revocation before throwing: reuse must not be rolled back by an exception.
    Map<String, Object> result =
        tx.execute(
            s -> {
              var found =
                  db.find(
                      "select r.*,s.account_id,s.revoked from refresh_tokens r join sessions s on s.id=r.session_id join accounts a on a.id=s.account_id where r.hash=? and r.expires_at>now() and s.expires_at>now() and a.enabled and (not a.mfa_enabled or s.mfa_verified) for update of s,r",
                      Crypto.hash(token));
              if (found.isEmpty() || Boolean.TRUE.equals(found.get().get("revoked"))) return null;
              var row = found.get();
              UUID sid = Db.id(row.get("session_id"));
              if (Boolean.TRUE.equals(row.get("used"))) {
                db.exec("update sessions set revoked=true where id=?", sid);
                return null;
              }
              db.exec("update refresh_tokens set used=true where hash=?", Crypto.hash(token));
              return tokens(Db.id(row.get("account_id")), sid);
            });
    if (result == null)
      throw new Problem(401, "INVALID_REFRESH", "Phiên đã hết hạn hoặc bị thu hồi.");
    return result;
  }

  public Map<String, Object> user(UUID uid) {
    return db.one("select id,email,name,role,mfa_enabled,verified from accounts where id=?", uid);
  }

  public List<Map<String, Object>> sessions(UUID uid) {
    return db.rows(
        "select id,created_at,expires_at,revoked from sessions where account_id=? order by created_at desc",
        uid);
  }

  public void revoke(UUID uid, UUID sid) {
    db.exec("update sessions set revoked=true where account_id=? and id=?", uid, sid);
  }

  public String createToken(UUID uid, String purpose, int minutes) {
    String token = Crypto.token();
    db.exec(
        "insert into auth_tokens(hash,account_id,purpose,expires_at) values(?,?,?,now()+ make_interval(mins=>?))",
        Crypto.hash(token),
        uid,
        purpose,
        minutes);
    return token;
  }

  public UUID consume(String token, String purpose) {
    var row =
        db.find(
            "delete from auth_tokens where hash=? and purpose=? and expires_at>now() returning account_id",
            Crypto.hash(token),
            purpose);
    if (row.isEmpty())
      throw new Problem(400, "INVALID_TOKEN", "Mã không đúng, đã sử dụng hoặc hết hạn.");
    return Db.id(row.get().get("account_id"));
  }

  public Map<String, Object> mfaSetup(UUID uid) {
    var user = user(uid);
    if (Boolean.TRUE.equals(user.get("mfa_enabled"))) throw Problem.invalid("MFA đã được bật.");
    String secret = new DefaultSecretGenerator().generate();
    db.exec(
        "update accounts set mfa_secret=? where id=? and not mfa_enabled",
        crypto.encrypt(secret),
        uid);
    return Map.of(
        "secret",
        secret,
        "uri",
        "otpauth://totp/GearHub:" + user.get("email") + "?secret=" + secret + "&issuer=GearHub");
  }

  public void markMfaSession(UUID uid, UUID sid) {
    db.exec("update sessions set mfa_verified=true where id=? and account_id=?", sid, uid);
  }

  public Map<String, Object> mfaConfirm(UUID uid, String code) {
    return tx.execute(
        s -> {
          var user = db.one("select * from accounts where id=? for update", uid);
          if (Boolean.TRUE.equals(user.get("mfa_enabled")))
            throw Problem.invalid("MFA đã được bật.");
          if (!checkTotp(user, code)) throw Problem.invalid("Mã MFA không đúng.");
          db.exec("update accounts set mfa_enabled=true where id=?", uid);
          db.exec("delete from recovery_codes where account_id=?", uid);
          var codes = new ArrayList<String>();
          for (int i = 0; i < 10; i++) {
            String recovery = Crypto.token().substring(0, 16);
            codes.add(recovery);
            db.exec(
                "insert into recovery_codes(hash,account_id) values(?,?)",
                Crypto.hash(recovery),
                uid);
          }
          return Map.of("recoveryCodes", codes);
        });
  }

  public Map<String, Object> mfaChallenge(String token, String code) {
    return tx.execute(
        s -> {
          UUID uid = consume(token, "MFA");
          var user = db.one("select * from accounts where id=? and enabled for update", uid);
          boolean valid = checkTotp(user, code);
          if (!valid)
            valid =
                db.exec(
                        "delete from recovery_codes where account_id=? and hash=?",
                        uid,
                        Crypto.hash(code))
                    == 1;
          if (!valid) throw new Problem(401, "INVALID_MFA", "Mã MFA hoặc mã khôi phục không đúng.");
          return newSession(uid);
        });
  }

  private boolean checkTotp(Map<String, Object> user, String code) {
    if (user.get("mfa_secret") == null || !code.matches("[0-9]{6}")) return false;
    long current = System.currentTimeMillis() / 30000L, last = Db.number(user, "mfa_last_step");
    try {
      for (long step = current - 1; step <= current + 1; step++) {
        if (step <= last) continue;
        String expected =
            new DefaultCodeGenerator()
                .generate(crypto.decrypt(user.get("mfa_secret").toString()), step);
        if (MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.US_ASCII),
            code.getBytes(StandardCharsets.US_ASCII))) {
          db.exec("update accounts set mfa_last_step=? where id=?", step, Db.id(user.get("id")));
          return true;
        }
      }
      return false;
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  public Map<String, Object> oauthExchange(String code) {
    UUID uid = tx.execute(s -> consume(code, "OAUTH"));
    return completeLogin(db.one("select * from accounts where id=? and enabled", uid));
  }

  public static void passwordPolicy(String value) {
    if (value == null || value.length() < 12 || value.getBytes(StandardCharsets.UTF_8).length > 72)
      throw Problem.invalid("Mật khẩu cần ít nhất 12 ký tự và tối đa 72 byte UTF-8.");
  }
}
