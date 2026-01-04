package springhw.booking.integration.dto;

import java.time.LocalDate;

public class ConfirmAvailabilityRequest {
  private String requestId;
  private LocalDate startDate;
  private LocalDate endDate;

  public ConfirmAvailabilityRequest() {}

  public ConfirmAvailabilityRequest(String requestId, LocalDate startDate, LocalDate endDate) {
    this.requestId = requestId;
    this.startDate = startDate;
    this.endDate = endDate;
  }

  public String getRequestId() {
    return requestId;
  }

  public void setRequestId(String requestId) {
    this.requestId = requestId;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }
}
