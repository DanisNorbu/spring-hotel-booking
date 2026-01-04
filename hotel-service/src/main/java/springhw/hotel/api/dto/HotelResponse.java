package springhw.hotel.api.dto;

public class HotelResponse {
  private Long id;
  private String name;
  private String address;

  public HotelResponse(Long id, String name, String address) {
    this.id = id;
    this.name = name;
    this.address = address;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
  public String getAddress() { return address; }
}
