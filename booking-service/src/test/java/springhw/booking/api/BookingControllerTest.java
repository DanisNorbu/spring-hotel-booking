package springhw.booking.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTest {

  @Autowired
  MockMvc mvc;

  @Test
  void createBooking_withoutAuth_isRejected() throws Exception {
    mvc.perform(post("/api/bookings")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"requestId":"t-1","roomId":1,"autoSelect":false,"startDate":"2026-01-10","endDate":"2026-01-12"}
            """))
        .andExpect(status().is4xxClientError());
  }

  @Test
  void listBookings_withoutAuth_isRejected() throws Exception {
    mvc.perform(get("/api/bookings"))
        .andExpect(status().is4xxClientError());
  }
}
