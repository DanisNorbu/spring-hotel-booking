package springhw.hotel.service;

import java.util.List;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springhw.hotel.domain.HoldStatus;
import springhw.hotel.domain.Hotel;
import springhw.hotel.domain.Room;
import springhw.hotel.repo.RoomRepository;

@Service
public class RoomCrudService {

  private final RoomRepository roomRepository;
  private final HotelCrudService hotelCrudService;

  public RoomCrudService(RoomRepository roomRepository, HotelCrudService hotelCrudService) {
    this.roomRepository = roomRepository;
    this.hotelCrudService = hotelCrudService;
  }

  @Transactional
  public Room create(Long hotelId, String number, Boolean available) {
    Hotel hotel = hotelCrudService.getOrThrow(hotelId);

    Room r = new Room();
    r.setHotel(hotel);
    r.setNumber(number);
    if (available != null) {
      r.setAvailable(available);
    }
    r.setTimesBooked(0);
    return roomRepository.save(r);
  }

  @Transactional(readOnly = true)
  public List<Room> listAvailable() {
    return roomRepository.findByAvailableTrue();
  }

  @Transactional(readOnly = true)
  public List<Room> listAvailableForDates(LocalDate startDate, LocalDate endDate) {
    return roomRepository.listAvailableForDates(startDate, endDate, List.of(HoldStatus.HELD, HoldStatus.COMMITTED));
  }

  @Transactional(readOnly = true)
  public List<Room> recommendAvailable() {
    return roomRepository.findByAvailableTrueOrderByTimesBookedAscIdAsc();
  }

  @Transactional(readOnly = true)
  public List<Room> recommendAvailableForDates(LocalDate startDate, LocalDate endDate) {
    return roomRepository.recommendAvailableForDates(startDate, endDate, List.of(HoldStatus.HELD, HoldStatus.COMMITTED));
  }

  @Transactional(readOnly = true)
  public Room getOrThrow(Long id) {
    return roomRepository
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Room not found: " + id));
  }

  @Transactional
  public Room update(Long id, Long hotelId, String number, Boolean available) {
    Room room = getOrThrow(id);
    if (hotelId != null && (room.getHotel() == null || !hotelId.equals(room.getHotel().getId()))) {
      room.setHotel(hotelCrudService.getOrThrow(hotelId));
    }
    if (number != null) {
      room.setNumber(number);
    }
    if (available != null) {
      room.setAvailable(available);
    }
    return roomRepository.save(room);
  }

  @Transactional
  public void delete(Long id) {
    if (!roomRepository.existsById(id)) {
      throw new IllegalArgumentException("Room not found: " + id);
    }
    roomRepository.deleteById(id);
  }
}
