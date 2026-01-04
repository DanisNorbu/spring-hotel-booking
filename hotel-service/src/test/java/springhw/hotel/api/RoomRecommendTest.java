package springhw.hotel.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoomRecommendTest {

  @Autowired
  MockMvc mvc;

  @Test
  void recommendEndpoint_isReachable() throws Exception {
    mvc.perform(get("/api/rooms/recommend")
        .param("startDate", "2026-01-10")
        .param("endDate", "2026-01-12")
        .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().is4xxClientError());
  }
}
