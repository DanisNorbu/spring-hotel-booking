package springhw.hotel.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateRoomRequest {

  @NotNull
  @Min(1)
  private Long hotelId;

  @NotBlank
  private String number;

  // optional, default true if not provided
  private Boolean available;

  public Long getHotelId() { return hotelId; }
  public void setHotelId(Long hotelId) { this.hotelId = hotelId; }

  public String getNumber() { return number; }
  public void setNumber(String number) { this.number = number; }

  public Boolean getAvailable() { return available; }
  public void setAvailable(Boolean available) { this.available = available; }
}
