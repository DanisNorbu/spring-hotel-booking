package springhw.hotel.api;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import springhw.hotel.repo.RoomHoldRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoomRecommendAndInternalSecurityTest {

  @Autowired MockMvc mvc;
  @Autowired RoomHoldRepository roomHoldRepository;

  @BeforeEach
  void cleanup() {
    roomHoldRepository.deleteAll();
  }

  @Test
  void recommend_isSortedByTimesBookedThenId_forUser() throws Exception {
    mvc.perform(get("/api/rooms/recommend")
            .with(jwt().jwt(j -> j.subject("1").claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .param("startDate", "2026-01-10")
            .param("endDate", "2026-01-12")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        // seed data order: room 2 (0), 4 (1), 5 (1), 1 (2), 6 (3)
        .andExpect(jsonPath("$[0].id").value(2))
        .andExpect(jsonPath("$[1].id").value(4))
        .andExpect(jsonPath("$[2].id").value(5))
        .andExpect(jsonPath("$[3].id").value(1))
        .andExpect(jsonPath("$[4].id").value(6));
  }

  @Test
  void internalConfirmAvailability_isForbiddenForUser_andAllowedForInternal() throws Exception {
    String body = """
        {"requestId":"t-int-1","startDate":"2026-01-10","endDate":"2026-01-12"}
        """;

    mvc.perform(post("/api/rooms/2/confirm-availability")
            .with(jwt().jwt(j -> j.subject("1").claim("roles", List.of("USER")))
                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isForbidden());

    mvc.perform(post("/api/rooms/2/confirm-availability")
            .with(jwt().jwt(j -> j.subject("svc").claim("roles", List.of("INTERNAL")))
                .authorities(new SimpleGrantedAuthority("ROLE_INTERNAL")))
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.roomId").value(2))
        .andExpect(jsonPath("$.status").value("HELD"));
  }
}
