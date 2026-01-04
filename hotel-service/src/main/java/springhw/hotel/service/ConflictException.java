package springhw.hotel.service;

/**
 * Used to return HTTP 409 (Conflict) for business rule violations
 * such as overlapping bookings / holds.
 */
public class ConflictException extends RuntimeException {
  public ConflictException(String message) {
    super(message);
  }
}
