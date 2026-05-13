package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payment details")
public class PaymentDTO {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID bookingId;
    @Schema(example = "TXN-20260509-0001")
    private String transactionId;
    @Schema(example = "240000.0")
    private Double amount;
    @Schema(example = "VNPAY")
    private String paymentMethod;
    @Schema(example = "SUCCESS")
    private String status;
    @Schema(example = "2026-05-09T16:15:24")
    private LocalDateTime paidAt;
}
