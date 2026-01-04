package springhw.booking.security;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ServiceTokenProvider {

  private final JwtTokenService jwtTokenService;

  private volatile String token;
  private volatile Instant expiresAt = Instant.EPOCH;

  public ServiceTokenProvider(JwtTokenService jwtTokenService) {
    this.jwtTokenService = jwtTokenService;
  }

  public String internalToken() {
    Instant now = Instant.now();

    if (token == null || now.plusSeconds(5).isAfter(expiresAt)) {
      synchronized (this) {
        if (token == null || now.plusSeconds(5).isAfter(expiresAt)) {
          String newToken = jwtTokenService.issueInternalServiceToken("booking-service");

          this.token = newToken;
          this.expiresAt = now.plusSeconds(240);
        }
      }
    }
    return token;
  }
}
