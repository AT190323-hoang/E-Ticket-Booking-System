package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Movie details")
public class MovieDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "Avengers: Endgame")
    @NotBlank
    @Size(max = 255)
    private String title;
    @Schema(example = "Superhero movie about the final battle")
    @Size(max = 1000)
    private String description;
    @Schema(example = "Anthony Russo, Joe Russo")
    @Size(max = 255)
    private String directorName;
    @Schema(example = "Action")
    @Size(max = 500)
    private String genre;
    @Schema(example = "181")
    @Positive
    private Integer durationMinutes;
    @Schema(example = "2019-04-26T00:00:00")
    private LocalDateTime releaseDate;
    @Schema(example = "https://example.com/poster.jpg")
    @Size(max = 500)
    private String posterUrl;
    @Schema(example = "4.8")
    private Double rating;
    @Schema(example = "true")
    private Boolean isActive;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a movie")
class CreateMovieRequest {
    @Schema(example = "Avengers: Endgame")
    private String title;
    @Schema(example = "Superhero movie about the final battle")
    private String description;
    @Schema(example = "Anthony Russo, Joe Russo")
    private String directorName;
    @Schema(example = "Action")
    private String genre;
    @Schema(example = "181")
    private Integer durationMinutes;
    @Schema(example = "2019-04-26T00:00:00")
    private LocalDateTime releaseDate;
    @Schema(example = "https://example.com/poster.jpg")
    private String posterUrl;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update a movie")
class UpdateMovieRequest {
    @Schema(example = "Avengers: Endgame")
    private String title;
    @Schema(example = "Superhero movie about the final battle")
    private String description;
    @Schema(example = "Anthony Russo, Joe Russo")
    private String directorName;
    @Schema(example = "Action")
    private String genre;
    @Schema(example = "181")
    private Integer durationMinutes;
    @Schema(example = "https://example.com/poster.jpg")
    private String posterUrl;
}
