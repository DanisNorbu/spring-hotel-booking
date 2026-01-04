package springhw.booking.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import springhw.booking.integration.dto.ConfirmAvailabilityRequest;
import springhw.booking.integration.dto.RoomAvailabilityResponse;
import springhw.booking.integration.dto.RoomResponse;
import springhw.booking.security.ServiceTokenProvider;

@Component
public class HotelClient {

  private final RestTemplate hotelRestTemplate;
  private final ServiceTokenProvider serviceTokenProvider;

  public HotelClient(RestTemplate hotelRestTemplate, ServiceTokenProvider serviceTokenProvider) {
    this.hotelRestTemplate = hotelRestTemplate;
    this.serviceTokenProvider = serviceTokenProvider;
  }

  public List<RoomResponse> listAvailableRooms() {
    HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
    ResponseEntity<RoomResponse[]> resp = hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms",
        HttpMethod.GET,
        entity,
        RoomResponse[].class
    );
    return List.of(resp.getBody() == null ? new RoomResponse[0] : resp.getBody());
  }

  public List<RoomResponse> getRecommendedRooms() {
    HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
    ResponseEntity<RoomResponse[]> resp = hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms/recommend",
        HttpMethod.GET,
        entity,
        RoomResponse[].class
    );
    return List.of(resp.getBody() == null ? new RoomResponse[0] : resp.getBody());
  }

  public List<RoomResponse> getRecommendedRooms(LocalDate startDate, LocalDate endDate) {
    HttpEntity<Void> entity = new HttpEntity<>(authHeaders());
    ResponseEntity<RoomResponse[]> resp = hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms/recommend?startDate={startDate}&endDate={endDate}",
        HttpMethod.GET,
        entity,
        RoomResponse[].class,
        startDate,
        endDate
    );
    return List.of(resp.getBody() == null ? new RoomResponse[0] : resp.getBody());
  }

  @Retry(name = "hotel")
  @CircuitBreaker(name = "hotel")
  public RoomAvailabilityResponse confirmAvailability(Long roomId, ConfirmAvailabilityRequest req) {
    HttpEntity<ConfirmAvailabilityRequest> entity = new HttpEntity<>(req, authHeaders());
    ResponseEntity<RoomAvailabilityResponse> resp = hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms/{id}/confirm-availability",
        HttpMethod.POST,
        entity,
        RoomAvailabilityResponse.class,
        roomId
    );
    return resp.getBody();
  }

  @Retry(name = "hotel")
  @CircuitBreaker(name = "hotel")
  public void release(Long roomId, String requestId) {
    HttpEntity<String> entity = new HttpEntity<>(
        "{\"requestId\": \"" + requestId + "\"}",
        authHeaders()
    );
    hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms/{id}/release",
        HttpMethod.POST,
        entity,
        Void.class,
        roomId
    );
  }

  @Retry(name = "hotel")
  @CircuitBreaker(name = "hotel")
  public void commit(Long roomId, String requestId) {
    HttpEntity<String> entity = new HttpEntity<>(
        "{\"requestId\": \"" + requestId + "\"}",
        authHeaders()
    );
    hotelRestTemplate.exchange(
        "http://hotel-service/api/rooms/{id}/commit",
        HttpMethod.POST,
        entity,
        Void.class,
        roomId
    );
  }

  private HttpHeaders authHeaders() {
    HttpHeaders h = new HttpHeaders();
    h.setContentType(MediaType.APPLICATION_JSON);
    h.setBearerAuth(serviceTokenProvider.internalToken());
    return h;
  }
}
