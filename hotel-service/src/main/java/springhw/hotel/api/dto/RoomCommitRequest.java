package springhw.hotel.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * INTERNAL: finalizes a hold after booking-service confirmed the booking.
 */
public class RoomCommitRequest {

  @NotBlank
  private String requestId;

  public String getRequestId() {
    return requestId;
  }

  public void setRequestId(String requestId) {
    this.requestId = requestId;
  }
}
