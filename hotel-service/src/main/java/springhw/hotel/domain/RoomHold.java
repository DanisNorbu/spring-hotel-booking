package springhw.hotel.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "room_holds",
    indexes = {
      @Index(name = "idx_room_holds_room_status", columnList = "room_id,status"),
      @Index(name = "idx_room_holds_room_dates", columnList = "room_id,start_date,end_date")
    },
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_room_holds_request_id", columnNames = "request_id")
    })
public class RoomHold {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "room_id", nullable = false)
  private Room room;

  @Column(name = "request_id", nullable = false, updatable = false)
  private String requestId;

  @Column(name = "start_date", nullable = false)
  private LocalDate startDate;

  @Column(name = "end_date", nullable = false)
  private LocalDate endDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private HoldStatus status = HoldStatus.HELD;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt = OffsetDateTime.now();

  protected RoomHold() {}

  public RoomHold(Room room, String requestId, LocalDate startDate, LocalDate endDate) {
    this.room = room;
    this.requestId = requestId;
    this.startDate = startDate;
    this.endDate = endDate;
    this.status = HoldStatus.HELD;
  }

  public Long getId() {
    return id;
  }

  public Room getRoom() {
    return room;
  }

  public String getRequestId() {
    return requestId;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public HoldStatus getStatus() {
    return status;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public void release() {
    this.status = HoldStatus.RELEASED;
  }

  public void commit() {
    this.status = HoldStatus.COMMITTED;
  }
}
