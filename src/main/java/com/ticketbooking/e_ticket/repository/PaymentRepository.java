package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Payment;
import com.ticketbooking.e_ticket.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByBooking(Booking booking);
}
