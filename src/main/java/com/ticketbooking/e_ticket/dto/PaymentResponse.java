package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payment processing result")
public class PaymentResponse {
    @Schema(example = "TXN-20260509-0001")
    private String transactionId;
    @Schema(example = "SUCCESS")
    private String status;
    @Schema(example = "120000.0")
    private Double amount;
    @Schema(example = "2026-05-09T16:15:24")
    private LocalDateTime paidAt;
}
