package springhw.booking.service;

import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springhw.booking.api.ConflictException;
import springhw.booking.api.NotFoundException;
import springhw.booking.domain.Role;
import springhw.booking.domain.User;
import springhw.booking.repo.UserRepository;

@Service
public class UserAdminService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserAdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public User create(String username, String rawPassword, String roleStr) {
    userRepository.findByUsername(username).ifPresent(u -> {
      throw new ConflictException("Username already taken: " + username);
    });

    Role role = parseRole(roleStr);

    User u = new User();
    u.setUsername(username);
    u.setPassword(passwordEncoder.encode(rawPassword));
    u.setRole(role);
    return userRepository.save(u);
  }

  @Transactional
  public User update(Long id, String username, String rawPassword, String roleStr) {
    User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));

    if (username != null && !username.isBlank() && !username.equals(u.getUsername())) {
      userRepository.findByUsername(username).ifPresent(existing -> {
        if (!existing.getId().equals(id)) {
          throw new ConflictException("Username already taken: " + username);
        }
      });
      u.setUsername(username);
    }

    if (rawPassword != null && !rawPassword.isBlank()) {
      u.setPassword(passwordEncoder.encode(rawPassword));
    }

    if (roleStr != null && !roleStr.isBlank()) {
      u.setRole(parseRole(roleStr));
    }

    return userRepository.save(u);
  }

  @Transactional
  public void delete(Long id) {
    if (!userRepository.existsById(id)) {
      throw new NotFoundException("User not found: " + id);
    }
    userRepository.deleteById(id);
  }

  private static Role parseRole(String roleStr) {
    try {
      return Role.valueOf(roleStr.trim().toUpperCase(Locale.ROOT));
    } catch (Exception e) {
      throw new IllegalArgumentException("Unsupported role: " + roleStr + " (expected USER or ADMIN)");
    }
  }
}
