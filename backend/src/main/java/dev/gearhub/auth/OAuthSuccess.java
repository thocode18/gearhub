package dev.gearhub.auth;

import dev.gearhub.common.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class OAuthSuccess implements AuthenticationSuccessHandler {
  private final Db db;
  private final AuthService auth;
  private final TransactionTemplate tx;
  private final String publicUrl;

  public OAuthSuccess(
      Db db,
      AuthService auth,
      TransactionTemplate tx,
      @Value("${gearhub.public-url}") String publicUrl) {
    this.db = db;
    this.auth = auth;
    this.tx = tx;
    this.publicUrl = publicUrl;
  }

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest req, HttpServletResponse res, Authentication authentication)
      throws IOException {
    try {
      var identity = (OidcUser) authentication.getPrincipal();
      if (!Boolean.TRUE.equals(identity.getEmailVerified())) throw Problem.denied();
      UUID link =
          req.getSession(false) == null
              ? null
              : (UUID) req.getSession(false).getAttribute("linkUser");
      String code =
          tx.execute(
              s -> {
                var existing =
                    db.find(
                        "select account_id from oauth_accounts where provider='google' and subject=?",
                        identity.getSubject());
                UUID uid;
                if (link != null) {
                  db.one("select id from accounts where id=? and enabled", link);
                  uid = link;
                  if (existing.isPresent() && !Db.id(existing.get().get("account_id")).equals(uid))
                    throw Problem.denied();
                } else if (existing.isPresent()) uid = Db.id(existing.get().get("account_id"));
                else {
                  String email = identity.getEmail().toLowerCase(Locale.ROOT);
                  if (db.find("select id from accounts where email=?", email).isPresent())
                    throw new Problem(
                        409,
                        "LINK_REQUIRED",
                        "Đăng nhập bằng mật khẩu rồi liên kết Google trong trang bảo mật.");
                  uid = UUID.randomUUID();
                  db.exec(
                      "insert into accounts(id,email,name,role,verified) values(?,?,?,'CUSTOMER',true)",
                      uid,
                      email,
                      identity.getFullName() == null ? email : identity.getFullName());
                }
                db.exec(
                    "insert into oauth_accounts(provider,subject,account_id) values('google',?,?) on conflict do nothing",
                    identity.getSubject(),
                    uid);
                var linked =
                    db.one(
                        "select account_id from oauth_accounts where provider='google' and subject=?",
                        identity.getSubject());
                if (!Db.id(linked.get("account_id")).equals(uid)) throw Problem.denied();
                return auth.createToken(uid, "OAUTH", 1);
              });
      // OAuth uses a temporary HTTP session for state only, never as API authentication.
      req.getSession().invalidate();
      org.springframework.security.core.context.SecurityContextHolder.clearContext();
      res.sendRedirect(publicUrl + "/oauth/callback#code=" + code);
    } catch (Exception e) {
      if (req.getSession(false) != null) req.getSession(false).invalidate();
      org.springframework.security.core.context.SecurityContextHolder.clearContext();
      res.sendRedirect(publicUrl + "/login?error=oauth-link-required");
    }
  }
}
