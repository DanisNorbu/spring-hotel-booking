package springhw.hotel.api.dto;

public class RoomStatsResponse {
  private Long roomId;
  private Long hotelId;
  private String number;
  private boolean available;
  private long timesBooked;
  private Long committedHoldsOverlapping; // for optional date range stats

  public RoomStatsResponse() {}

  public RoomStatsResponse(
      Long roomId, Long hotelId, String number, boolean available, long timesBooked, Long committedHoldsOverlapping) {
    this.roomId = roomId;
    this.hotelId = hotelId;
    this.number = number;
    this.available = available;
    this.timesBooked = timesBooked;
    this.committedHoldsOverlapping = committedHoldsOverlapping;
  }

  public Long getRoomId() { return roomId; }
  public void setRoomId(Long roomId) { this.roomId = roomId; }

  public Long getHotelId() { return hotelId; }
  public void setHotelId(Long hotelId) { this.hotelId = hotelId; }

  public String getNumber() { return number; }
  public void setNumber(String number) { this.number = number; }

  public boolean isAvailable() { return available; }
  public void setAvailable(boolean available) { this.available = available; }

  public long getTimesBooked() { return timesBooked; }
  public void setTimesBooked(long timesBooked) { this.timesBooked = timesBooked; }

  public Long getCommittedHoldsOverlapping() { return committedHoldsOverlapping; }
  public void setCommittedHoldsOverlapping(Long committedHoldsOverlapping) { this.committedHoldsOverlapping = committedHoldsOverlapping; }
}
