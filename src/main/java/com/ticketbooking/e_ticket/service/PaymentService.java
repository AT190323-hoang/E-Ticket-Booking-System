package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.PaymentDTO;
import com.ticketbooking.e_ticket.dto.ProcessPaymentRequest;
import com.ticketbooking.e_ticket.dto.PaymentResponse;
import java.util.UUID;

public interface PaymentService {
    PaymentDTO getPaymentById(UUID id);
    PaymentDTO getPaymentByBookingId(UUID bookingId);
    PaymentDTO getPaymentByTransactionId(String transactionId);
    PaymentResponse processPayment(ProcessPaymentRequest request);
    PaymentDTO refundPayment(UUID paymentId);
}
