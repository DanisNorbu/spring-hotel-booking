package springhw.booking.integration.dto;

import java.time.LocalDate;

public class RoomAvailabilityResponse {
  private Long holdId;
  private String status;
  private Long roomId;
  private LocalDate startDate;
  private LocalDate endDate;

  public RoomAvailabilityResponse() {}

  public Long getHoldId() { return holdId; }
  public void setHoldId(Long holdId) { this.holdId = holdId; }

  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }

  public Long getRoomId() { return roomId; }
  public void setRoomId(Long roomId) { this.roomId = roomId; }

  public LocalDate getStartDate() { return startDate; }
  public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

  public LocalDate getEndDate() { return endDate; }
  public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
