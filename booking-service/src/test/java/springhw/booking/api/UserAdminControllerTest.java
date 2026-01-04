package springhw.booking.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserAdminControllerTest {

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper objectMapper;

  private String tokenFor(String username, String password) throws Exception {
    String resp = mvc.perform(
            post("/api/user/auth")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

    JsonNode node = objectMapper.readTree(resp);
    return node.get("token").asText();
  }

  @Test
  void createUser_asAdmin_ok() throws Exception {
    String adminToken = tokenFor("admin", "admin123");

    mvc.perform(
            post("/api/user")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"u2\",\"password\":\"pass\",\"role\":\"USER\"}"))
        .andExpect(status().isCreated());
  }

  @Test
  void createUser_asUser_forbidden() throws Exception {
    String userToken = tokenFor("user", "user123");

    mvc.perform(
            post("/api/user")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"u3\",\"password\":\"pass\",\"role\":\"USER\"}"))
        .andExpect(status().isForbidden());
  }
}
