package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MovieRepository extends JpaRepository<Movie, UUID> {
    List<Movie> findByIsActiveTrue();
    List<Movie> findByTitleContainingIgnoreCase(String title);
    List<Movie> findByGenreContainingIgnoreCase(String genre);
    
    @Query("SELECT m FROM Movie m WHERE m.isActive = true AND m.rating >= :minRating")
    List<Movie> findTopRatedMovies(Double minRating);
}
