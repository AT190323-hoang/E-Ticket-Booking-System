package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update user profile")
public class UpdateUserRequest {
    @Schema(example = "Nguyen Van A")
    @NotBlank
    @Size(max = 255)
    private String fullName;
    @Schema(example = "0900000002")
    @Pattern(regexp = "^[0-9]{9,15}$", message = "Phone must be 9-15 digits")
    private String phone;
}
