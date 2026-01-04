package springhw.booking.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO returned by BookingController.
 *
 * IMPORTANT: keep constructor params in the same order as used in BookingController.
 */
public class BookingResponse {

  private Long id;
  private Long userId;
  private Long roomId;
  private String status;
  private String requestId;

  private LocalDate startDate;
  private LocalDate endDate;

  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Instant createdAt;

  public BookingResponse() {
  }

  public BookingResponse(
      Long id,
      Long userId,
      Long roomId,
      String status,
      String requestId,
      LocalDate startDate,
      LocalDate endDate,
      Instant createdAt
  ) {
    this.id = id;
    this.userId = userId;
    this.roomId = roomId;
    this.status = status;
    this.requestId = requestId;
    this.startDate = startDate;
    this.endDate = endDate;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public Long getRoomId() {
    return roomId;
  }

  public void setRoomId(Long roomId) {
    this.roomId = roomId;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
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

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }
}
