package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.ReviewDTO;
import java.util.List;
import java.util.UUID;

public interface ReviewService {
    ReviewDTO getReviewById(UUID id);
    List<ReviewDTO> getReviewsByMovie(UUID movieId);
    List<ReviewDTO> getReviewsByUser(UUID userId);
    ReviewDTO createReview(UUID userId, ReviewDTO reviewDTO);
    ReviewDTO updateReview(UUID id, ReviewDTO reviewDTO);
    void deleteReview(UUID id);
    Double getAverageMovieRating(UUID movieId);
}
