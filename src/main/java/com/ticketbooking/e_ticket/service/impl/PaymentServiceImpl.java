package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.PaymentDTO;
import com.ticketbooking.e_ticket.dto.ProcessPaymentRequest;
import com.ticketbooking.e_ticket.dto.PaymentResponse;
import com.ticketbooking.e_ticket.entity.Payment;
import com.ticketbooking.e_ticket.entity.Booking;
import com.ticketbooking.e_ticket.event.PaymentEvent;
import com.ticketbooking.e_ticket.exception.PaymentException;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.PaymentRepository;
import com.ticketbooking.e_ticket.repository.BookingRepository;
import com.ticketbooking.e_ticket.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    private static final String PAYMENT_TOPIC = "payment-events";

    @Override
    public PaymentDTO getPaymentById(UUID id) {
        log.debug("Fetching payment with id: {}", id);
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return convertToDTO(payment);
    }

    @Override
    public PaymentDTO getPaymentByBookingId(UUID bookingId) {
        log.debug("Fetching payment for booking: {}", bookingId);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        Payment payment = paymentRepository.findByBooking(booking)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking"));
        return convertToDTO(payment);
    }

    @Override
    public PaymentDTO getPaymentByTransactionId(String transactionId) {
        log.debug("Fetching payment by transaction id: {}", transactionId);
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with transaction id: " + transactionId));
        return convertToDTO(payment);
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        log.info("Processing payment for booking: {}", request.getBookingId());

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.PENDING && 
            booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new PaymentException("Invalid booking status for payment");
        }

        // Create payment record
        String transactionId = generateTransactionId();
        Payment payment = Payment.builder()
                .booking(booking)
                .transactionId(transactionId)
                .amount(booking.getTotalPrice())
                .paymentMethod(Payment.PaymentMethod.valueOf(request.getPaymentMethod()))
                .status(Payment.PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Simulate payment processing
        boolean paymentSuccess = processPaymentWithProvider(booking, savedPayment, request.getPaymentMethod());

        if (paymentSuccess) {
            savedPayment.setStatus(Payment.PaymentStatus.SUCCESS);
            savedPayment.setPaidAt(LocalDateTime.now());
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        } else {
            savedPayment.setStatus(Payment.PaymentStatus.FAILED);
        }

        Payment updatedPayment = paymentRepository.save(savedPayment);

        // Publish payment event
        publishPaymentEvent(updatedPayment, booking);

        return PaymentResponse.builder()
                .transactionId(transactionId)
                .status(updatedPayment.getStatus().toString())
                .amount(updatedPayment.getAmount())
                .paidAt(updatedPayment.getPaidAt())
                .build();
    }

    @Override
    @Transactional
    public PaymentDTO refundPayment(UUID paymentId) {
        log.info("Processing refund for payment: {}", paymentId);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new PaymentException("Can only refund successful payments");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        Payment refundedPayment = paymentRepository.save(payment);

        // Publish refund event
        publishPaymentEvent(refundedPayment, refundedPayment.getBooking());

        return convertToDTO(refundedPayment);
    }

    private boolean processPaymentWithProvider(Booking booking, Payment payment, String paymentMethod) {
        try {
            log.info("Processing {} payment of {} for booking {}", 
                     paymentMethod, payment.getAmount(), booking.getBookingReference());
            // Simulate payment gateway call
            Thread.sleep(500);
            // 95% success rate for demo
            return Math.random() < 0.95;
        } catch (Exception e) {
            log.error("Payment processing failed", e);
            return false;
        }
    }

    private void publishPaymentEvent(Payment payment, Booking booking) {
        try {
            PaymentEvent event = PaymentEvent.builder()
                    .eventType("payment." + payment.getStatus().toString().toLowerCase())
                    .paymentId(payment.getId())
                    .bookingId(booking.getId())
                    .transactionId(payment.getTransactionId())
                    .amount(payment.getAmount())
                    .paymentMethod(payment.getPaymentMethod().toString())
                    .status(payment.getStatus().toString())
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .eventTimestamp(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(PAYMENT_TOPIC, payment.getTransactionId(), event);
            log.info("Payment event published: {} for payment {}", event.getEventType(), payment.getId());
        } catch (Exception e) {
            log.error("Failed to publish payment event", e);
        }
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    private PaymentDTO convertToDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .transactionId(payment.getTransactionId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod().toString())
                .status(payment.getStatus().toString())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
