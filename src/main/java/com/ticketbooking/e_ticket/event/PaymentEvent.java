package com.ticketbooking.e_ticket.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String eventType; // payment.initiated, payment.success, payment.failed
    private UUID paymentId;
    private UUID bookingId;
    private String transactionId;
    private Double amount;
    private String paymentMethod;
    private String status;
    private UUID userId;
    private String userEmail;
    private LocalDateTime eventTimestamp;
}
