package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Theater details")
public class TheaterDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "Galaxy Cinema")
    @NotBlank
    @Size(max = 255)
    private String name;
    @Schema(example = "Downtown branch")
    @NotBlank
    @Size(max = 255)
    private String location;
    @Schema(example = "Ho Chi Minh City")
    @NotBlank
    @Size(max = 255)
    private String city;
    @Schema(example = "8")
    @Positive
    private Integer totalScreens;
    @Schema(example = "02812345678")
    @Size(max = 20)
    private String phoneNumber;
    @Schema(example = "123 Main Street")
    @Size(max = 500)
    private String address;
    @Schema(example = "true")
    private Boolean isActive;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a theater")
class CreateTheaterRequest {
    @Schema(example = "Galaxy Cinema")
    private String name;
    @Schema(example = "Downtown branch")
    private String location;
    @Schema(example = "Ho Chi Minh City")
    private String city;
    @Schema(example = "8")
    private Integer totalScreens;
    @Schema(example = "02812345678")
    private String phoneNumber;
    @Schema(example = "123 Main Street")
    private String address;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update a theater")
class UpdateTheaterRequest {
    @Schema(example = "Galaxy Cinema")
    private String name;
    @Schema(example = "Downtown branch")
    private String location;
    @Schema(example = "8")
    private Integer totalScreens;
    @Schema(example = "02812345678")
    private String phoneNumber;
    @Schema(example = "123 Main Street")
    private String address;
}
