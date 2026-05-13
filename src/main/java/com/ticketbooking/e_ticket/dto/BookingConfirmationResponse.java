package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Booking confirmation response")
public class BookingConfirmationResponse {
    @Schema(example = "BK-20260509-0001")
    private String bookingReference;
    @Schema(example = "240000.0")
    private Double totalPrice;
    @Schema(example = "2")
    private Integer numberOfSeats;
    @Schema(example = "Booking created successfully")
    private String message;
}
