package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Review;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByMovie(Movie movie);
    List<Review> findByUser(User user);
    Optional<Review> findByMovieAndUser(Movie movie, User user);
    
    @Query("SELECT r FROM Review r WHERE r.movie = :movie AND r.isActive = true")
    List<Review> findActiveReviewsByMovie(Movie movie);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.movie = :movie AND r.isActive = true")
    Double calculateAverageRating(Movie movie);
}
