package springhw.booking.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateBookingRequest {

  /** Idempotency key for create booking. */
  @NotBlank
  private String requestId;

  /** User id. If omitted, will be taken from JWT. */
  private Long userId;

  /** If true, service will try to auto-select a room using /api/rooms/recommend. */
  @NotNull
  private Boolean autoSelect = Boolean.FALSE;

  /** Required when autoSelect=false. */
  private Long roomId;

  @NotNull
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate startDate;

  @NotNull
  @JsonFormat(pattern = "yyyy-MM-dd")
  private LocalDate endDate;

  public String getRequestId() {
    return requestId;
  }

  public void setRequestId(String requestId) {
    this.requestId = requestId;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public Boolean getAutoSelect() {
    return autoSelect;
  }

  public void setAutoSelect(Boolean autoSelect) {
    this.autoSelect = autoSelect;
  }

  public Long getRoomId() {
    return roomId;
  }

  public void setRoomId(Long roomId) {
    this.roomId = roomId;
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
