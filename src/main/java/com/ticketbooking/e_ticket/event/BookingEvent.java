package com.ticketbooking.e_ticket.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String eventType; // booking.created, booking.confirmed, booking.cancelled
    private UUID bookingId;
    private String bookingReference;
    private UUID userId;
    private String userEmail;
    private UUID showTimeId;
    private UUID movieId;
    private String movieTitle;
    private Integer numberOfSeats;
    private Double totalPrice;
    private LocalDateTime eventTimestamp;
    private String bookingStatus;
}
