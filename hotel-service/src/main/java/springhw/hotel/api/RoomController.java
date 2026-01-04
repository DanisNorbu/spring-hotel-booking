package springhw.hotel.api;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import springhw.hotel.api.dto.CreateRoomRequest;
import springhw.hotel.api.dto.RoomAvailabilityRequest;
import springhw.hotel.api.dto.RoomAvailabilityResponse;
import springhw.hotel.api.dto.RoomCommitRequest;
import springhw.hotel.api.dto.RoomReleaseRequest;
import springhw.hotel.api.dto.RoomResponse;
import springhw.hotel.domain.RoomHold;
import springhw.hotel.domain.Room;
import springhw.hotel.service.RoomAvailabilityService;
import springhw.hotel.service.RoomCrudService;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

  private final RoomCrudService roomCrudService;
  private final RoomAvailabilityService roomAvailabilityService;

  public RoomController(RoomCrudService roomCrudService, RoomAvailabilityService roomAvailabilityService) {
    this.roomCrudService = roomCrudService;
    this.roomAvailabilityService = roomAvailabilityService;
  }

  // USER: list all operationally available rooms
  @GetMapping
  public List<RoomResponse> listAvailable(
      @RequestParam(value = "startDate", required = false)
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
      LocalDate startDate,
      @RequestParam(value = "endDate", required = false)
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
      LocalDate endDate
  ) {
    var rooms = (startDate != null && endDate != null)
        ? roomCrudService.listAvailableForDates(startDate, endDate)
        : roomCrudService.listAvailable();
    return rooms.stream().map(RoomController::toResponse).toList();
  }

  // USER: list available rooms sorted by timesBooked asc, then id asc
  @GetMapping("/recommend")
  public List<RoomResponse> recommend(
      @RequestParam(value = "startDate", required = false)
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
      LocalDate startDate,
      @RequestParam(value = "endDate", required = false)
      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
      LocalDate endDate
  ) {
    var rooms = (startDate != null && endDate != null)
        ? roomCrudService.recommendAvailableForDates(startDate, endDate)
        : roomCrudService.recommendAvailable();
    return rooms.stream().map(RoomController::toResponse).toList();
  }

  // ADMIN: get a room by id
  @GetMapping("/{id}")
  public RoomResponse get(@PathVariable("id") Long id) {
    return toResponse(roomCrudService.getOrThrow(id));
  }

  // ADMIN: create a room
  @PostMapping
  public ResponseEntity<RoomResponse> create(@Valid @RequestBody CreateRoomRequest request) {
    Room created = roomCrudService.create(request.getHotelId(), request.getNumber(), request.getAvailable());

    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(created.getId())
        .toUri();

    return ResponseEntity.created(location).body(toResponse(created));
  }

  // ADMIN: update a room
  @PutMapping("/{id}")
  public RoomResponse update(@PathVariable("id") Long id, @Valid @RequestBody CreateRoomRequest request) {
    return toResponse(roomCrudService.update(id, request.getHotelId(), request.getNumber(), request.getAvailable()));
  }

  // ADMIN: delete a room
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    roomCrudService.delete(id);
  }

  // INTERNAL: two-phase confirmation (hold)
  @PostMapping("/{id}/confirm-availability")
  public RoomAvailabilityResponse confirmAvailability(
      @PathVariable("id") Long roomId,
      @Valid @RequestBody RoomAvailabilityRequest request
  ) {
    RoomHold hold = roomAvailabilityService.confirmAvailability(
        roomId,
        request.getRequestId(),
        request.getStartDate(),
        request.getEndDate()
    );
    return toAvailabilityResponse(hold);
  }

  // INTERNAL: compensation action (release hold)
  @PostMapping("/{id}/release")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void release(
      @PathVariable("id") Long roomId,
      @Valid @RequestBody RoomReleaseRequest request
  ) {
    roomAvailabilityService.release(roomId, request.getRequestId());
  }

  // INTERNAL: finalize hold after booking CONFIRMED
  @PostMapping("/{id}/commit")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void commit(
      @PathVariable("id") Long roomId,
      @Valid @RequestBody RoomCommitRequest request
  ) {
    roomAvailabilityService.commit(roomId, request.getRequestId());
  }

  private static RoomResponse toResponse(Room room) {
    return new RoomResponse(
        room.getId(),
        room.getHotel().getId(),
        room.getNumber(),
        room.isAvailable(),
        room.getTimesBooked()
    );
  }

  private static RoomAvailabilityResponse toAvailabilityResponse(RoomHold hold) {
    return new RoomAvailabilityResponse(
        hold.getId(),
        hold.getStatus().name(),
        hold.getRoom().getId(),
        hold.getStartDate(),
        hold.getEndDate()
    );
  }
}
