package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Review details")
public class ReviewDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(description = "Reviewed movie")
    @NotNull
    private MovieDTO movie;
    @Schema(description = "Reviewer user")
    private UserDTO user;
    @Schema(example = "5")
    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;
    @Schema(example = "Great movie, worth watching!")
    @Size(max = 2000)
    private String comment;
    @Schema(example = "true")
    private Boolean isActive;
}
