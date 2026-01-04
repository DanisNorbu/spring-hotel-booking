package springhw.hotel.api.dto;

import java.time.LocalDate;

public record RoomAvailabilityResponse(
    Long holdId,
    String status,
    Long roomId,
    LocalDate startDate,
    LocalDate endDate
) {}