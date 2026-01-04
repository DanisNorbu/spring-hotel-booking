package springhw.booking.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import springhw.booking.api.dto.AdminCreateUserRequest;
import springhw.booking.api.dto.AdminUpdateUserRequest;
import springhw.booking.api.dto.UserResponse;
import springhw.booking.domain.User;
import springhw.booking.service.UserAdminService;

@RestController
@RequestMapping("/api/user")
public class UserAdminController {

  private final UserAdminService userAdminService;

  public UserAdminController(UserAdminService userAdminService) {
    this.userAdminService = userAdminService;
  }

  /** ADMIN: create user */
  @PostMapping
  public ResponseEntity<UserResponse> create(@Valid @RequestBody AdminCreateUserRequest req) {
    User saved = userAdminService.create(req.getUsername(), req.getPassword(), req.getRole());
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .query("id={id}").buildAndExpand(saved.getId()).toUri();
    return ResponseEntity.created(location).body(toResponse(saved));
  }

  /** ADMIN: update user (patch semantics) */
  @PatchMapping
  public UserResponse update(@Valid @RequestBody AdminUpdateUserRequest req) {
    User updated = userAdminService.update(req.getId(), req.getUsername(), req.getPassword(), req.getRole());
    return toResponse(updated);
  }

  /** ADMIN: delete user */
  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@RequestParam("id") @NotNull Long id) {
    userAdminService.delete(id);
  }

  private static UserResponse toResponse(User u) {
    return new UserResponse(u.getId(), u.getUsername(), u.getRole().name());
  }
}
