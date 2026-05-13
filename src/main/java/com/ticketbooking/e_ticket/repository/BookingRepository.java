package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Booking;
import com.ticketbooking.e_ticket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByUser(User user);
    
    @Query("SELECT b FROM Booking b WHERE b.user = :user ORDER BY b.createdAt DESC")
    List<Booking> findUserBookingHistory(User user);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.showTime.id = :showTimeId AND (b.status = 'CONFIRMED' OR b.status = 'PENDING')")
    long countActiveBookingsByShowTime(UUID showTimeId);
    
    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' AND b.createdAt < :beforeDateTime")
    List<Booking> findExpiredPendingBookings(LocalDateTime beforeDateTime);
}
