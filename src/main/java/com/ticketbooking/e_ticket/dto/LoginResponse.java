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
@Schema(description = "Login response with JWT token and user profile")
public class LoginResponse {
    @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;
    @Schema(description = "Authenticated user profile")
    private UserDTO user;
}
