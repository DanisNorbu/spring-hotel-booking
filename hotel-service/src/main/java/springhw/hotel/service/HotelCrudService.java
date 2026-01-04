package springhw.hotel.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springhw.hotel.domain.Hotel;
import springhw.hotel.repo.HotelRepository;
import springhw.hotel.repo.RoomRepository;

@Service
public class HotelCrudService {

  private final HotelRepository hotelRepository;
  private final RoomRepository roomRepository;

  public HotelCrudService(HotelRepository hotelRepository, RoomRepository roomRepository) {
    this.hotelRepository = hotelRepository;
    this.roomRepository = roomRepository;
  }

  @Transactional
  public Hotel create(String name, String address) {
    Hotel hotel = new Hotel();
    hotel.setName(name);
    hotel.setAddress(address);
    return hotelRepository.save(hotel);
  }

  @Transactional(readOnly = true)
  public List<Hotel> list() {
    return hotelRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Hotel getOrThrow(Long id) {
    return hotelRepository
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Hotel not found: " + id));
  }

  @Transactional
  public Hotel update(Long id, String name, String address) {
    Hotel hotel = getOrThrow(id);
    hotel.setName(name);
    hotel.setAddress(address);
    // JPA would dirty-check, but save() keeps it explicit and works even if entity
    // is detached.
    return hotelRepository.save(hotel);
  }

  @Transactional
  public void delete(Long id) {
    if (!hotelRepository.existsById(id)) {
      throw new IllegalArgumentException("Hotel not found: " + id);
    }
    // Rooms have FK to hotel, so remove rooms first.
    roomRepository.deleteByHotel_Id(id);
    hotelRepository.deleteById(id);
  }
}
