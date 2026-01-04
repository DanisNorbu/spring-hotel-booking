package springhw.hotel.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springhw.hotel.domain.HoldStatus;
import springhw.hotel.domain.Room;
import springhw.hotel.domain.RoomHold;
import springhw.hotel.repo.RoomHoldRepository;
import springhw.hotel.repo.RoomRepository;

@Service
public class RoomAvailabilityService {

  private final RoomRepository roomRepository;
  private final RoomHoldRepository roomHoldRepository;

  public RoomAvailabilityService(RoomRepository roomRepository, RoomHoldRepository roomHoldRepository) {
    this.roomRepository = roomRepository;
    this.roomHoldRepository = roomHoldRepository;
  }

  @Transactional
  public RoomHold confirmAvailability(Long roomId, String requestId, LocalDate startDate, LocalDate endDate) {
    validateDates(startDate, endDate);

    Optional<RoomHold> existing = roomHoldRepository.findByRequestId(requestId);
    if (existing.isPresent()) {
      RoomHold hold = existing.get();
      if (!hold.getRoom().getId().equals(roomId)) {
        throw new ConflictException("requestId already used for another room: " + requestId);
      }
      if (hold.getStatus() == HoldStatus.RELEASED) {
        throw new ConflictException("requestId already released: " + requestId);
      }
      // Idempotent replay: return the already HELD hold.
      return hold;
    }

    Room room = roomRepository
        .findById(roomId)
        .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));

    if (!room.isAvailable()) {
      throw new ConflictException("Room is not operationally available: " + roomId);
    }

    // Overlap check: [start, end) intersects existing hold/commit [start, end)
    boolean overlaps = roomHoldRepository
        .existsByRoom_IdAndStatusInAndStartDateLessThanAndEndDateGreaterThan(
            roomId,
            List.of(HoldStatus.HELD, HoldStatus.COMMITTED),
            endDate,
            startDate);
    if (overlaps) {
      throw new ConflictException("Room is already held for the given dates: " + roomId);
    }

    try {
      RoomHold hold = new RoomHold(room, requestId, startDate, endDate);
      return roomHoldRepository.save(hold);
    } catch (DataIntegrityViolationException e) {
      // Most likely a race on requestId unique constraint; re-read for idempotency.
      return roomHoldRepository.findByRequestId(requestId)
          .filter(h -> h.getStatus() == HoldStatus.HELD)
          .orElseThrow(() -> e);
    }
  }

  @Transactional
  public void release(Long roomId, String requestId) {
    Optional<RoomHold> existing = roomHoldRepository.findByRequestIdAndRoom_Id(requestId, roomId);
    if (existing.isEmpty()) {
      return; // idempotent
    }
    RoomHold hold = existing.get();
    if (hold.getStatus() == HoldStatus.RELEASED) {
      return; // idempotent
    }
    if (hold.getStatus() == HoldStatus.COMMITTED) {
      // A committed booking should not be released.
      throw new ConflictException("Cannot release a committed hold: " + requestId);
    }
    hold.release();
    roomHoldRepository.save(hold);
  }

  @Transactional
  public void commit(Long roomId, String requestId) {
    Optional<RoomHold> existing = roomHoldRepository.findByRequestIdAndRoom_Id(requestId, roomId);
    if (existing.isEmpty()) {
      throw new ConflictException("Hold not found for requestId=" + requestId);
    }
    RoomHold hold = existing.get();
    if (hold.getStatus() == HoldStatus.RELEASED) {
      throw new ConflictException("Hold already released for requestId=" + requestId);
    }
    if (hold.getStatus() == HoldStatus.COMMITTED) {
      return; // idempotent
    }

    // Lock room row and increment stats.
    Room room = roomRepository.findByIdForUpdate(roomId)
        .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
    room.setTimesBooked(room.getTimesBooked() + 1);
    roomRepository.save(room);

    hold.commit();
    roomHoldRepository.save(hold);
  }

  private void validateDates(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("startDate and endDate are required");
    }
    if (!startDate.isBefore(endDate)) {
      throw new IllegalArgumentException("startDate must be before endDate");
    }
  }
}
