package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, UUID> {
    List<Theater> findByIsActiveTrue();
    List<Theater> findByCity(String city);
    List<Theater> findByNameContainingIgnoreCase(String name);
}
