package springhw.booking.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import springhw.booking.domain.User;

/**
 * Issues HS256 JWT tokens.
 *
 * Why Nimbus directly?
 * - It avoids Spring's JwsHeader API differences across versions.
 * - booking-service already has nimbus-jose-jwt via spring-security-oauth2-jose.
 */
@Service
public class JwtTokenService {

  private final byte[] secretBytes;
  private final String issuer;
  private final long ttlSeconds;
  private final long serviceTtlSeconds;

  public JwtTokenService(
      @Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.issuer:booking-service}") String issuer,
      @Value("${app.jwt.ttl-seconds:3600}") long ttlSeconds,
      @Value("${app.jwt.service-ttl-seconds:300}") long serviceTtlSeconds) {
    this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
    this.issuer = issuer;
    this.ttlSeconds = ttlSeconds;
    this.serviceTtlSeconds = serviceTtlSeconds;
  }

  /** Token for end users (USER/ADMIN). */
  public String issueUserToken(User user) {
    return issueToken(
        String.valueOf(user.getId()),
        user.getUsername(),
        List.of(user.getRole().name()),
        ttlSeconds);
  }

  /** Token for internal service-to-service calls (ROLE_INTERNAL). */
  public String issueInternalServiceToken(String serviceName) {
    return issueToken(serviceName, serviceName, List.of("INTERNAL"), serviceTtlSeconds);
  }

  private String issueToken(String subject, String username, List<String> roles, long ttl) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(ttl);

    JWTClaimsSet claims = new JWTClaimsSet.Builder()
        .issuer(issuer)
        .subject(subject)
        .issueTime(Date.from(now))
        .expirationTime(Date.from(exp))
        .claim("username", username)
        // IMPORTANT: SecurityConfig reads authorities from claim "roles"
        .claim("roles", roles)
        .build();

    SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
    try {
      jwt.sign(new MACSigner(secretBytes));
    } catch (JOSEException e) {
      throw new IllegalStateException("Failed to sign JWT", e);
    }
    return jwt.serialize();
  }
}
