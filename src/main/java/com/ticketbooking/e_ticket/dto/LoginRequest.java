package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for user login")
public class LoginRequest {
    @Schema(example = "user@eticket.local")
    @NotBlank
    @Email
    @Size(max = 255)
    private String email;
    @Schema(example = "User@123")
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;
}
