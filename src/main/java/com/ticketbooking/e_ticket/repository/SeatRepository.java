package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Seat;
import com.ticketbooking.e_ticket.entity.ShowTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeatRepository extends JpaRepository<Seat, UUID> {
    List<Seat> findByShowTime(ShowTime showTime);
    Optional<Seat> findByShowTimeAndSeatNumber(ShowTime showTime, String seatNumber);
    
    @Query("SELECT s FROM Seat s WHERE s.showTime = :showTime AND s.status = 'AVAILABLE'")
    List<Seat> findAvailableSeats(ShowTime showTime);
    
    @Query("SELECT s FROM Seat s WHERE s.showTime = :showTime AND s.status = 'BOOKED'")
    List<Seat> findBookedSeats(ShowTime showTime);
    
    long countByShowTimeAndStatusIs(ShowTime showTime, String status);
}
