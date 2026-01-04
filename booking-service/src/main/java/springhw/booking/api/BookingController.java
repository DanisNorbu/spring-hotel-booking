package springhw.booking.api;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import springhw.booking.api.dto.BookingResponse;
import springhw.booking.api.dto.CreateBookingRequest;
import springhw.booking.domain.Booking;
import springhw.booking.service.BookingSagaService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

  private final BookingSagaService bookingSagaService;

  public BookingController(BookingSagaService bookingSagaService) {
    this.bookingSagaService = bookingSagaService;
  }

  @PostMapping
  public BookingResponse create(
      Authentication auth,
      @Valid @RequestBody CreateBookingRequest request) {

    Long callerId = currentUserId(auth);

    request.setUserId(callerId);

    return toResponse(bookingSagaService.createBooking(request));
  }

  @GetMapping
  public List<BookingResponse> list(
      Authentication auth,
      @RequestParam(name = "userId", required = false) Long userId) {

    Long callerId = currentUserId(auth);

    Long effectiveUserId = isAdmin(auth) && userId != null ? userId : callerId;

    return bookingSagaService.listForUser(effectiveUserId).stream()
        .map(BookingController::toResponse)
        .toList();
  }

  @GetMapping("/{id}")
  public BookingResponse get(
      Authentication auth,
      @PathVariable(name = "id") Long id,
      @RequestParam(name = "userId", required = false) Long userId) {

    Long callerId = currentUserId(auth);
    Long effectiveUserId = isAdmin(auth) && userId != null ? userId : callerId;

    return toResponse(bookingSagaService.getForUserOrThrow(id, effectiveUserId));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cancel(
      Authentication auth,
      @PathVariable(name = "id") Long id,
      @RequestParam(name = "userId", required = false) Long userId) {

    Long callerId = currentUserId(auth);
    Long effectiveUserId = isAdmin(auth) && userId != null ? userId : callerId;

    bookingSagaService.cancel(id, effectiveUserId);
  }

  private static Long currentUserId(Authentication auth) {
    if (auth instanceof JwtAuthenticationToken jat) {
      Jwt jwt = jat.getToken();
      return Long.valueOf(jwt.getSubject());
    }
    throw new IllegalStateException("JWT authentication is required");
  }

  private static boolean isAdmin(Authentication auth) {
    return auth.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(a -> a.equals("ROLE_ADMIN"));
  }

  private static BookingResponse toResponse(Booking b) {
    return new BookingResponse(
        b.getId(),
        b.getUser() != null ? b.getUser().getId() : null,
        b.getRoomId(),
        b.getStatus().name(),
        b.getRequestId(),
        b.getStartDate(),
        b.getEndDate(),
        b.getCreatedAt());
  }
}
