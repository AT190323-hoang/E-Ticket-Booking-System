package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Booking details")
public class BookingDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "BK-20260509-0001")
    private String bookingReference;
    @Schema(description = "User who made the booking")
    private UserDTO user;
    @Schema(description = "Scheduled showtime")
    private ShowTimeDTO showTime;
    @Schema(example = "2")
    private Integer numberOfSeats;
    @Schema(example = "240000.0")
    private Double totalPrice;
    @Schema(example = "CONFIRMED")
    private String status;
    @Schema(example = "Near the screen")
    private String specialRequest;
}
