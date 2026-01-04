package springhw.hotel.security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  JwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {
    SecretKey key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable());

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/actuator/**").permitAll()

        // Swagger / OpenAPI (public for local dev)
        .requestMatchers("/swagger-ui/**").permitAll()
        .requestMatchers("/swagger-ui.html").permitAll()
        .requestMatchers("/v3/api-docs/**").permitAll()

        // INTERNAL (service-to-service) endpoints
        .requestMatchers(HttpMethod.POST, "/api/rooms/*/confirm-availability").hasRole("INTERNAL")
        .requestMatchers(HttpMethod.POST, "/api/rooms/*/release").hasRole("INTERNAL")
        .requestMatchers(HttpMethod.POST, "/api/rooms/*/commit").hasRole("INTERNAL")

        // USER read-only endpoints (also allowed for ADMIN / INTERNAL)
        .requestMatchers(HttpMethod.GET, "/api/hotels/**").hasAnyRole("USER", "ADMIN", "INTERNAL")
        .requestMatchers(HttpMethod.GET, "/api/rooms/**").hasAnyRole("USER", "ADMIN", "INTERNAL")

        // ADMIN management endpoints
        .requestMatchers(HttpMethod.POST, "/api/hotels/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/hotels/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/hotels/**").hasRole("ADMIN")

        .requestMatchers(HttpMethod.POST, "/api/rooms/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.PUT, "/api/rooms/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.DELETE, "/api/rooms/**").hasRole("ADMIN")

        .anyRequest().authenticated());

    http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter())));
    return http.build();
  }

  @Bean
  JwtAuthenticationConverter jwtAuthConverter() {
    JwtGrantedAuthoritiesConverter gac = new JwtGrantedAuthoritiesConverter();
    gac.setAuthorityPrefix("ROLE_");
    gac.setAuthoritiesClaimName("roles");

    JwtAuthenticationConverter jac = new JwtAuthenticationConverter();
    jac.setJwtGrantedAuthoritiesConverter(gac);
    return jac;
  }
}
