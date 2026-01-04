package springhw.booking.service;

import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import springhw.booking.api.dto.CreateBookingRequest;
import springhw.booking.api.ConflictException;
import springhw.booking.api.NotFoundException;
import springhw.booking.domain.Booking;
import springhw.booking.domain.BookingStatus;
import springhw.booking.domain.User;
import springhw.booking.integration.HotelClient;
import springhw.booking.integration.dto.ConfirmAvailabilityRequest;
import springhw.booking.integration.dto.RoomAvailabilityResponse;
import springhw.booking.integration.dto.RoomResponse;
import springhw.booking.repo.BookingRepository;
import springhw.booking.repo.UserRepository;

@Service
public class BookingSagaService {

  private static final Logger log = LoggerFactory.getLogger(BookingSagaService.class);

  private final BookingRepository bookingRepository;
  private final UserRepository userRepository;
  private final HotelClient hotelClient;

  public BookingSagaService(BookingRepository bookingRepository, UserRepository userRepository, HotelClient hotelClient) {
    this.bookingRepository = bookingRepository;
    this.userRepository = userRepository;
    this.hotelClient = hotelClient;
  }

  public Booking createBooking(CreateBookingRequest req) {
    validateDates(req.getStartDate(), req.getEndDate());

    Booking existing = bookingRepository.findByRequestId(req.getRequestId()).orElse(null);
    if (existing != null) {
      log.info("Idempotent createBooking hit requestId={}, bookingId={}", req.getRequestId(), existing.getId());
      return existing;
    }

    // 1) Local transaction: create PENDING
    Booking booking = createPending(req);
    String requestId = booking.getRequestId();

    Long selectedRoomId = null;
    boolean holdCreated = false;
    try {
      if (Boolean.TRUE.equals(req.getAutoSelect())) {
        selectedRoomId = selectAndHoldRecommendedRoom(req, requestId);
      } else {
        if (req.getRoomId() == null) {
          throw new IllegalArgumentException("roomId is required when autoSelect=false");
        }
        selectedRoomId = req.getRoomId();
        confirmHold(selectedRoomId, req, requestId);
      }
      holdCreated = true;

      // 2) Local transaction: confirm
      Booking confirmed = confirmBooking(booking.getId(), selectedRoomId);
      log.info("Booking confirmed bookingId={}, requestId={}, roomId={}", confirmed.getId(), requestId, selectedRoomId);

      // 3) Remote finalize: commit hold + increment timesBooked in hotel-service
      try {
        hotelClient.commit(selectedRoomId, requestId);
      } catch (RuntimeException e) {
        log.warn("Commit failed, cancelling booking bookingId={}, requestId={}, roomId={}, err={}",
            booking.getId(), requestId, selectedRoomId, e.getMessage());
        cancelBooking(booking.getId());
        safeRelease(selectedRoomId, requestId);
        throw e;
      }
      return confirmed;
    } catch (HttpClientErrorException.Conflict e) {
      log.warn("Hotel reported conflict for bookingId={}, requestId={}, roomId={}", booking.getId(), requestId, selectedRoomId);
      cancelBooking(booking.getId());
      throw new ConflictException("Room is not available for the selected dates");
    } catch (RuntimeException e) {
      log.warn("Create booking failed bookingId={}, requestId={}, roomId={}, err={}", booking.getId(), requestId, selectedRoomId, e.getMessage());
      cancelBooking(booking.getId());
      if (holdCreated && selectedRoomId != null) {
        safeRelease(selectedRoomId, requestId);
      }
      throw e;
    }
  }

  public List<Booking> listForUser(Long userId) {
    if (userId == null) {
      throw new IllegalArgumentException("userId is required");
    }
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    return bookingRepository.findAllByUserOrderByCreatedAtDesc(user);
  }

  public Booking getForUserOrThrow(Long bookingId, Long userId) {
    Booking booking = bookingRepository.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
    if (userId != null && booking.getUser() != null && !booking.getUser().getId().equals(userId)) {
      throw new NotFoundException("Booking not found: " + bookingId);
    }
    return booking;
  }

  public void cancel(Long bookingId, Long userId) {
    Booking booking = getForUserOrThrow(bookingId, userId);
    if (booking.getStatus() == BookingStatus.CANCELLED) {
      return;
    }
    cancelBooking(booking.getId());
    if (booking.getRoomId() != null && booking.getRequestId() != null) {
      safeRelease(booking.getRoomId(), booking.getRequestId());
    }
  }

  private void validateDates(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("startDate and endDate are required");
    }
    if (!startDate.isBefore(endDate)) {
      throw new IllegalArgumentException("startDate must be before endDate");
    }
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  protected Booking createPending(CreateBookingRequest req) {
    User user = userRepository.findById(req.getUserId())
        .orElseThrow(() -> new NotFoundException("User not found: " + req.getUserId()));
    try {
      Booking booking = new Booking();
      booking.setUser(user);
      booking.setRequestId(req.getRequestId());
      booking.setRoomId(req.getRoomId());
      booking.setStartDate(req.getStartDate());
      booking.setEndDate(req.getEndDate());
      booking.setStatus(BookingStatus.PENDING);
      Booking saved = bookingRepository.saveAndFlush(booking);
      log.info("Booking created PENDING bookingId={}, requestId={}", saved.getId(), saved.getRequestId());
      return saved;
    } catch (DataIntegrityViolationException e) {
      // requestId unique -> fetch and return to make it idempotent
      return bookingRepository.findByRequestId(req.getRequestId()).orElseThrow(() -> e);
    }
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  protected Booking confirmBooking(Long bookingId, Long roomId) {
    Booking booking = bookingRepository.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
    booking.setRoomId(roomId);
    booking.setStatus(BookingStatus.CONFIRMED);
    return bookingRepository.save(booking);
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  protected void cancelBooking(Long bookingId) {
    Booking booking = bookingRepository.findById(bookingId)
        .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
    booking.setStatus(BookingStatus.CANCELLED);
    bookingRepository.save(booking);
  }

  private Long selectAndHoldRecommendedRoom(CreateBookingRequest req, String requestId) {
    List<RoomResponse> rooms = hotelClient.getRecommendedRooms(req.getStartDate(), req.getEndDate());
    if (rooms.isEmpty()) {
      throw new ConflictException("No available rooms to recommend");
    }
    for (RoomResponse room : rooms) {
      try {
        confirmHold(room.getId(), req, requestId);
        return room.getId();
      } catch (HttpClientErrorException.Conflict e) {
        // try next
      }
    }
    throw new ConflictException("No rooms available for the selected dates");
  }

  private RoomAvailabilityResponse confirmHold(Long roomId, CreateBookingRequest req, String requestId) {
    ConfirmAvailabilityRequest holdReq = new ConfirmAvailabilityRequest();
    holdReq.setRequestId(requestId);
    holdReq.setStartDate(req.getStartDate());
    holdReq.setEndDate(req.getEndDate());
    return hotelClient.confirmAvailability(roomId, holdReq);
  }

  private void safeRelease(Long roomId, String requestId) {
    try {
      hotelClient.release(roomId, requestId);
      log.info("Released hold roomId={}, requestId={}", roomId, requestId);
    } catch (HttpStatusCodeException e) {
      log.warn("Failed to release hold roomId={}, requestId={}, status={}, msg={}", roomId, requestId, e.getStatusCode(), e.getMessage());
    } catch (RuntimeException e) {
      log.warn("Failed to release hold roomId={}, requestId={}, err={}", roomId, requestId, e.getMessage());
    }
  }
}
