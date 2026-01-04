package springhw.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import springhw.hotel.domain.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
}
