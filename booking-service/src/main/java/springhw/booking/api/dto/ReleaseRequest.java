package springhw.booking.api.dto;

import jakarta.validation.constraints.NotBlank;

public class ReleaseRequest {
  @NotBlank
  private String requestId;

  public String getRequestId() {
    return requestId;
  }

  public void setRequestId(String requestId) {
    this.requestId = requestId;
  }
}
