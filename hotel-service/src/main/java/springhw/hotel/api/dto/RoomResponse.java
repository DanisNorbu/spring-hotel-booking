package springhw.hotel.api.dto;

public class RoomResponse {
  private Long id;
  private Long hotelId;
  private String number;
  private boolean available;
  private long timesBooked;

  public RoomResponse(Long id, Long hotelId, String number, boolean available, long timesBooked) {
    this.id = id;
    this.hotelId = hotelId;
    this.number = number;
    this.available = available;
    this.timesBooked = timesBooked;
  }

  public Long getId() { return id; }
  public Long getHotelId() { return hotelId; }
  public String getNumber() { return number; }
  public boolean isAvailable() { return available; }
  public long getTimesBooked() { return timesBooked; }
}
