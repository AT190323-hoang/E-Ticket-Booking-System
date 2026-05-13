package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Showtime details")
public class ShowTimeDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(description = "Movie being shown")
    @NotNull
    private MovieDTO movie;
    @Schema(description = "Theater for the showtime")
    @NotNull
    private TheaterDTO theater;
    @Schema(example = "3")
    @Positive
    private Integer screenNumber;
    @Schema(example = "2026-05-09T19:30:00")
    @NotNull
    private LocalDateTime showDateTime;
    @Schema(example = "120000.0")
    @Positive
    private Double ticketPrice;
    @Schema(example = "100")
    @Positive
    private Integer totalSeats;
    @Schema(example = "76")
    @Min(0)
    private Integer availableSeats;
    @Schema(example = "true")
    private Boolean isActive;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a showtime")
class CreateShowTimeRequest {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    @NotNull
    private UUID movieId;
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    @NotNull
    private UUID theaterId;
    @Schema(example = "3")
    @Positive
    private Integer screenNumber;
    @Schema(example = "2026-05-09T19:30:00")
    @NotNull
    private LocalDateTime showDateTime;
    @Schema(example = "120000.0")
    @Positive
    private Double ticketPrice;
    @Schema(example = "100")
    @Positive
    private Integer totalSeats;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update a showtime")
class UpdateShowTimeRequest {
    @Schema(example = "120000.0")
    @Positive
    private Double ticketPrice;
    @Schema(example = "100")
    @Positive
    private Integer totalSeats;
    @Schema(example = "76")
    @Min(0)
    private Integer availableSeats;
}
