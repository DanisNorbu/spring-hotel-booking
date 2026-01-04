package springhw.booking.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import springhw.booking.api.dto.AuthRequest;
import springhw.booking.api.dto.RegisterRequest;
import springhw.booking.api.dto.TokenResponse;
import springhw.booking.domain.Role;
import springhw.booking.domain.User;
import springhw.booking.repo.UserRepository;
import springhw.booking.security.JwtTokenService;

@RestController
@RequestMapping("/api/user")
public class UserAuthController {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenService jwtTokenService;

  public UserAuthController(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtTokenService jwtTokenService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenService = jwtTokenService;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public TokenResponse register(@Valid @RequestBody RegisterRequest req) {
    userRepository.findByUsername(req.getUsername()).ifPresent(u -> {
      throw new IllegalArgumentException("Username already taken: " + req.getUsername());
    });

    User user = new User();
    user.setUsername(req.getUsername());
    user.setPassword(passwordEncoder.encode(req.getPassword()));
    user.setRole(Role.USER);

    User saved = userRepository.save(user);
    return new TokenResponse(jwtTokenService.issueUserToken(saved));
  }

  @PostMapping("/auth")
  public TokenResponse auth(@Valid @RequestBody AuthRequest req) {
    User user = userRepository.findByUsername(req.getUsername())
        .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

    if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
      throw new UnauthorizedException("Invalid username or password");
    }

    return new TokenResponse(jwtTokenService.issueUserToken(user));
  }
}
