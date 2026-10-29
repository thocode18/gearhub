package dev.gearhub.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Instant;
import java.util.*;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
public class Tokens {
  private final NimbusJwtEncoder encoder;
  private final NimbusJwtDecoder decoder;

  public Tokens(@Value("${gearhub.jwt-secret}") String key) {
    byte[] bytes = Base64.getDecoder().decode(key);
    if (bytes.length < 32)
      throw new IllegalStateException("JWT_SECRET must be base64 of at least 32 bytes");
    var secret = new SecretKeySpec(bytes, "HmacSHA256");
    encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secret));
    decoder = NimbusJwtDecoder.withSecretKey(secret).macAlgorithm(MacAlgorithm.HS256).build();
    decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("gearhub"));
  }

  public String issue(UUID user, UUID session) {
    var now = Instant.now();
    var claims =
        JwtClaimsSet.builder()
            .issuer("gearhub")
            .subject(user.toString())
            .audience(List.of("gearhub-api"))
            .issuedAt(now)
            .expiresAt(now.plusSeconds(600))
            .claim("sid", session.toString())
            .build();
    return encoder
        .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
  }

  public Jwt decode(String value) {
    var jwt = decoder.decode(value);
    if (!jwt.getAudience().contains("gearhub-api")) throw new JwtException("Invalid audience");
    return jwt;
  }
}
