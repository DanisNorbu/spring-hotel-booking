package springhw.hotel.repo;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import springhw.hotel.domain.HoldStatus;
import springhw.hotel.domain.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

  List<Room> findByAvailableTrue();

  List<Room> findByAvailableTrueOrderByTimesBookedAscIdAsc();

  @Query("""
      select r from Room r
      where r.available = true
        and not exists (
          select 1 from RoomHold h
          where h.room = r
            and h.status in :statuses
            and h.startDate < :endDate
            and h.endDate > :startDate
        )
      order by r.timesBooked asc, r.id asc
      """)
  List<Room> recommendAvailableForDates(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate,
      @Param("statuses") Collection<HoldStatus> statuses);

  @Query("""
      select r from Room r
      where r.available = true
        and not exists (
          select 1 from RoomHold h
          where h.room = r
            and h.status in :statuses
            and h.startDate < :endDate
            and h.endDate > :startDate
        )
      order by r.id asc
      """)
  List<Room> listAvailableForDates(
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate,
      @Param("statuses") Collection<HoldStatus> statuses);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from Room r where r.id = :id")
  Optional<Room> findByIdForUpdate(@Param("id") Long id);

  void deleteByHotel_Id(Long hotelId);
}
