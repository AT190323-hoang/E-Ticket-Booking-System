package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.ReviewDTO;
import com.ticketbooking.e_ticket.exception.AuthenticationException;
import com.ticketbooking.e_ticket.service.ReviewService;
import com.ticketbooking.e_ticket.util.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtProvider jwtProvider;

    @GetMapping("/{id}")
    public ResponseEntity<ReviewDTO> getReviewById(@PathVariable UUID id) {
        log.info("Fetching review with id: {}", id);
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ReviewDTO>> getReviewsByMovie(@PathVariable UUID movieId) {
        log.info("Fetching reviews for movie: {}", movieId);
        return ResponseEntity.ok(reviewService.getReviewsByMovie(movieId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewDTO>> getReviewsByUser(@PathVariable UUID userId) {
        log.info("Fetching reviews by user: {}", userId);
        return ResponseEntity.ok(reviewService.getReviewsByUser(userId));
    }

    @GetMapping("/movie/{movieId}/rating")
    public ResponseEntity<Double> getAverageMovieRating(@PathVariable UUID movieId) {
        log.info("Getting average rating for movie: {}", movieId);
        return ResponseEntity.ok(reviewService.getAverageMovieRating(movieId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ReviewDTO> createReview(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        log.info("Creating review for movie: {}", reviewDTO.getMovie().getId());
        String jwtToken = token != null && token.startsWith("Bearer ") ? token.substring(7) : token;
        UUID userId = jwtProvider.getUserIdFromToken(jwtToken);
        if (userId == null) {
            throw new AuthenticationException("Invalid authorization token");
        }
        ReviewDTO createdReview = reviewService.createReview(userId, reviewDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ReviewDTO> updateReview(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        log.info("Updating review with id: {}", id);
        return ResponseEntity.ok(reviewService.updateReview(id, reviewDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        log.info("Deleting review with id: {}", id);
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
