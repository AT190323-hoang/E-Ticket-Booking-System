package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.ReviewDTO;
import com.ticketbooking.e_ticket.entity.Review;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.entity.User;
import com.ticketbooking.e_ticket.event.ReviewEvent;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.ReviewRepository;
import com.ticketbooking.e_ticket.repository.MovieRepository;
import com.ticketbooking.e_ticket.repository.UserRepository;
import com.ticketbooking.e_ticket.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final KafkaTemplate<String, ReviewEvent> kafkaTemplate;

    private static final String REVIEW_TOPIC = "review-events";

    @Override
    public ReviewDTO getReviewById(UUID id) {
        log.debug("Fetching review with id: {}", id);
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        return convertToDTO(review);
    }

    @Override
    public List<ReviewDTO> getReviewsByMovie(UUID movieId) {
        log.debug("Fetching reviews for movie: {}", movieId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        return reviewRepository.findActiveReviewsByMovie(movie)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReviewDTO> getReviewsByUser(UUID userId) {
        log.debug("Fetching reviews by user: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return reviewRepository.findByUser(user)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReviewDTO createReview(UUID userId, ReviewDTO reviewDTO) {
        log.info("Creating review for movie {} by user {}", reviewDTO.getMovie().getId(), userId);

        Movie movie = movieRepository.findById(reviewDTO.getMovie().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if user already reviewed this movie
        if (reviewRepository.findByMovieAndUser(movie, user).isPresent()) {
            log.warn("User {} already reviewed movie {}", userId, movie.getId());
            throw new IllegalStateException("You have already reviewed this movie");
        }

        Review review = Review.builder()
                .movie(movie)
                .user(user)
                .rating(reviewDTO.getRating())
                .comment(reviewDTO.getComment())
                .isActive(true)
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update movie rating
        updateMovieAverageRating(movie.getId());

        // Publish review event
        publishReviewEvent(savedReview, "review.created");

        return convertToDTO(savedReview);
    }

    @Override
    @Transactional
    public ReviewDTO updateReview(UUID id, ReviewDTO reviewDTO) {
        log.info("Updating review with id: {}", id);
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());

        Review updatedReview = reviewRepository.save(review);

        // Update movie rating
        updateMovieAverageRating(review.getMovie().getId());

        // Publish review event
        publishReviewEvent(updatedReview, "review.updated");

        return convertToDTO(updatedReview);
    }

    @Override
    @Transactional
    public void deleteReview(UUID id) {
        log.info("Deleting review with id: {}", id);
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        review.setIsActive(false);
        reviewRepository.save(review);

        // Update movie rating
        updateMovieAverageRating(review.getMovie().getId());

        // Publish review deleted event
        publishReviewEvent(review, "review.deleted");
    }

    @Override
    public Double getAverageMovieRating(UUID movieId) {
        log.debug("Getting average rating for movie: {}", movieId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Double average = reviewRepository.calculateAverageRating(movie);
        return average != null ? average : 0.0;
    }

    private void updateMovieAverageRating(UUID movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Double averageRating = reviewRepository.calculateAverageRating(movie);
        movie.setRating(averageRating != null ? averageRating : 0.0);
        movieRepository.save(movie);
    }

    private void publishReviewEvent(Review review, String eventType) {
        try {
            ReviewEvent event = ReviewEvent.builder()
                    .eventType(eventType)
                    .reviewId(review.getId())
                    .movieId(review.getMovie().getId())
                    .movieTitle(review.getMovie().getTitle())
                    .userId(review.getUser().getId())
                    .userName(review.getUser().getFullName())
                    .rating(review.getRating())
                    .comment(review.getComment())
                    .eventTimestamp(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(REVIEW_TOPIC, review.getMovie().getId().toString(), event);
            log.info("Review event published: {} for review {}", eventType, review.getId());
        } catch (Exception e) {
            log.error("Failed to publish review event", e);
        }
    }

    private ReviewDTO convertToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .isActive(review.getIsActive())
                .build();
    }
}
