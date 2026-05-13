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
@Schema(description = "User profile details")
public class UserDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "user@eticket.local")
    private String email;
    @Schema(example = "Nguyen Van A")
    private String fullName;
    @Schema(example = "0900000002")
    private String phone;
    @Schema(example = "true")
    private Boolean isActive;
    @Schema(example = "USER")
    private String role;
}
