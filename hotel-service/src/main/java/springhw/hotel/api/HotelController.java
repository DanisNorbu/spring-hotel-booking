package springhw.hotel.api;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import springhw.hotel.api.dto.CreateHotelRequest;
import springhw.hotel.api.dto.HotelResponse;
import springhw.hotel.domain.Hotel;
import springhw.hotel.service.HotelCrudService;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

  private final HotelCrudService hotelCrudService;

  public HotelController(HotelCrudService hotelCrudService) {
    this.hotelCrudService = hotelCrudService;
  }

  @GetMapping
  public List<HotelResponse> list() {
    return hotelCrudService.list().stream().map(HotelController::toResponse).toList();
  }

  @GetMapping("/{id}")
  public HotelResponse get(@PathVariable("id") Long id) {
    return toResponse(hotelCrudService.getOrThrow(id));
  }

  @PostMapping
  public ResponseEntity<HotelResponse> create(@Valid @RequestBody CreateHotelRequest request) {
    Hotel created = hotelCrudService.create(request.getName(), request.getAddress());

    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(created.getId())
        .toUri();

    return ResponseEntity.created(location).body(toResponse(created));
  }

  @PutMapping("/{id}")
  public HotelResponse update(@PathVariable("id") Long id, @Valid @RequestBody CreateHotelRequest request) {
    return toResponse(hotelCrudService.update(id, request.getName(), request.getAddress()));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("id") Long id) {
    hotelCrudService.delete(id);
  }

  private static HotelResponse toResponse(Hotel hotel) {
    return new HotelResponse(hotel.getId(), hotel.getName(), hotel.getAddress());
  }
}
