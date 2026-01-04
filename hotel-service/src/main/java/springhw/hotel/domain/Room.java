package springhw.hotel.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms",
    indexes = {
        @Index(name = "idx_rooms_hotel_id", columnList = "hotel_id"),
        @Index(name = "idx_rooms_available", columnList = "available"),
        @Index(name = "idx_rooms_times_booked", columnList = "times_booked")
    })
public class Room {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "hotel_id", nullable = false)
  private Hotel hotel;

  @Column(nullable = false)
  private String number;

  @Column(nullable = false)
  private boolean available = true;

  @Column(name = "times_booked", nullable = false)
  private long timesBooked = 0;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Hotel getHotel() { return hotel; }
  public void setHotel(Hotel hotel) { this.hotel = hotel; }

  public String getNumber() { return number; }
  public void setNumber(String number) { this.number = number; }

  public boolean isAvailable() { return available; }
  public void setAvailable(boolean available) { this.available = available; }

  public long getTimesBooked() { return timesBooked; }
  public void setTimesBooked(long timesBooked) { this.timesBooked = timesBooked; }
}
