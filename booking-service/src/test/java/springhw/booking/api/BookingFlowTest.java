package springhw.booking.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import springhw.booking.domain.Booking;
import springhw.booking.domain.BookingStatus;
import springhw.booking.integration.HotelClient;
import springhw.booking.integration.dto.RoomAvailabilityResponse;
import springhw.booking.repo.BookingRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingFlowTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper om;
    @Autowired
    BookingRepository bookingRepository;

    @MockBean
    HotelClient hotelClient;

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor userJwt() {

        return jwt()
                .jwt(j -> j
                        .subject("1")
                        .claim("username", "user")
                        .claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @BeforeEach
    void setup() {
        bookingRepository.deleteAll();
        Mockito.reset(hotelClient);
    }

    @Test
    void createBooking_idempotentSameRequestId_returnsSameBooking() throws Exception {
        String requestId = "t-idem-1";
        Long roomId = 2L;

        RoomAvailabilityResponse ok = new RoomAvailabilityResponse();
        ok.setHoldId(100L);
        ok.setStatus("HELD");
        ok.setRoomId(roomId);

        when(hotelClient.confirmAvailability(eq(roomId), any())).thenReturn(ok);

        String body = """
                {"requestId":"%s","roomId":%d,"autoSelect":false,"startDate":"2026-05-10","endDate":"2026-05-12"}
                """.formatted(requestId, roomId);

        MvcResult r1 = mvc.perform(post("/api/bookings")
                .with(userJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode j1 = om.readTree(r1.getResponse().getContentAsString());
        long id1 = j1.get("id").asLong();

        MvcResult r2 = mvc.perform(post("/api/bookings")
                .with(userJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode j2 = om.readTree(r2.getResponse().getContentAsString());
        long id2 = j2.get("id").asLong();

        assertThat(id2).isEqualTo(id1);
        assertThat(bookingRepository.count()).isEqualTo(1);
        Booking b = bookingRepository.findByRequestId(requestId).orElseThrow();
        assertThat(b.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        verify(hotelClient, times(1)).confirmAvailability(eq(roomId), any());
        verify(hotelClient, times(1)).commit(eq(roomId), eq(requestId));
    }

    @Test
    void createBooking_whenHotelConflicts_returns409_andCancelsBooking() throws Exception {
        Long roomId = 2L;

        RoomAvailabilityResponse ok = new RoomAvailabilityResponse();
        ok.setHoldId(101L);
        ok.setStatus("HELD");
        ok.setRoomId(roomId);

        HttpClientErrorException conflict = HttpClientErrorException.create(
                HttpStatus.CONFLICT,
                "Conflict",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);

        when(hotelClient.confirmAvailability(eq(roomId), any()))
                .thenReturn(ok)
                .thenThrow(conflict);

        String body1 = """
                {"requestId":"t-ok-1","roomId":2,"autoSelect":false,"startDate":"2026-06-10","endDate":"2026-06-12"}
                """;
        mvc.perform(post("/api/bookings")
                .with(userJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body1))
                .andExpect(status().isOk());

        String req2 = "t-conflict-1";
        String body2 = """
                {"requestId":"%s","roomId":2,"autoSelect":false,"startDate":"2026-06-11","endDate":"2026-06-13"}
                """.formatted(req2);

        mvc.perform(post("/api/bookings")
                .with(userJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body2))
                .andExpect(status().isConflict());

        Booking b2 = bookingRepository.findByRequestId(req2).orElseThrow();
        assertThat(b2.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void createBooking_whenHotelIsDown_returns500_andCancelsBooking() throws Exception {
        Long roomId = 2L;
        String requestId = "t-down-1";

        when(hotelClient.confirmAvailability(eq(roomId), any()))
                .thenThrow(new ResourceAccessException("timeout"));

        String body = """
                {"requestId":"%s","roomId":2,"autoSelect":false,"startDate":"2026-07-10","endDate":"2026-07-12"}
                """.formatted(requestId);

        mvc.perform(post("/api/bookings")
                .with(userJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isInternalServerError());

        Booking b = bookingRepository.findByRequestId(requestId).orElseThrow();
        assertThat(b.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }
}
