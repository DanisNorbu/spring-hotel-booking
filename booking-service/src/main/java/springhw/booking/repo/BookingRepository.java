package springhw.booking.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import springhw.booking.domain.Booking;
import springhw.booking.domain.User;

public interface BookingRepository extends JpaRepository<Booking, Long> {
  Optional<Booking> findByRequestId(String requestId);
  List<Booking> findAllByUserOrderByCreatedAtDesc(User user);
}
