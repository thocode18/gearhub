package dev.gearhub.auth;

import dev.gearhub.common.Db;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class BearerFilter extends OncePerRequestFilter {
  private final Db db;
  private final Tokens tokens;
  private final boolean requireMfa;

  public BearerFilter(
      Db db, Tokens tokens, @Value("${gearhub.require-staff-mfa}") boolean requireMfa) {
    this.db = db;
    this.tokens = tokens;
    this.requireMfa = requireMfa;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String header = req.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      try {
        var jwt = tokens.decode(header.substring(7));
        var uid = Db.id(jwt.getSubject());
        var sid = Db.id(jwt.getClaimAsString("sid"));
        var user =
            db.one(
                "select a.*,s.mfa_verified from accounts a join sessions s on a.id=s.account_id where a.id=? and s.id=? and a.enabled and not s.revoked and s.expires_at>now()",
                uid,
                sid);
        String role = user.get("role").toString();
        if (requireMfa && !role.equals("CUSTOMER") && !Boolean.TRUE.equals(user.get("mfa_enabled")))
          role = "ENROLLMENT";
        if (Boolean.TRUE.equals(user.get("mfa_enabled"))
            && !Boolean.TRUE.equals(user.get("mfa_verified")))
          throw new org.springframework.security.oauth2.jwt.JwtException(
              "MFA required for this session");
        var actor = new Actor(uid, user.get("email").toString(), role, sid);
        SecurityContextHolder.getContext()
            .setAuthentication(
                new UsernamePasswordAuthenticationToken(
                    actor, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
      } catch (Exception e) {
        res.setStatus(401);
        res.setContentType("application/json");
        res.getWriter()
            .write("{\"code\":\"INVALID_SESSION\",\"message\":\"Phiên đăng nhập không hợp lệ.\"}");
        return;
      }
    }
    chain.doFilter(req, res);
  }
}
