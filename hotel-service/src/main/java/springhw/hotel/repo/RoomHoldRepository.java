package springhw.hotel.repo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import springhw.hotel.domain.HoldStatus;
import springhw.hotel.domain.RoomHold;

public interface RoomHoldRepository extends JpaRepository<RoomHold, Long> {

  Optional<RoomHold> findByRequestId(String requestId);

  Optional<RoomHold> findByRequestIdAndRoom_Id(String requestId, Long roomId);

  boolean existsByRoom_IdAndStatusAndStartDateLessThanAndEndDateGreaterThan(
      Long roomId, HoldStatus status, LocalDate endDate, LocalDate startDate);

  boolean existsByRoom_IdAndStatusInAndStartDateLessThanAndEndDateGreaterThan(
      Long roomId, Collection<HoldStatus> statuses, LocalDate endDate, LocalDate startDate);
}
