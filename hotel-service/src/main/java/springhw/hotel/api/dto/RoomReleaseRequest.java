package springhw.hotel.api.dto;

import jakarta.validation.constraints.NotBlank;

public class RoomReleaseRequest {

  @NotBlank
  private String requestId;

  public String getRequestId() {
    return requestId;
  }

  public void setRequestId(String requestId) {
    this.requestId = requestId;
  }
}
