package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.MovieDTO;
import com.ticketbooking.e_ticket.service.MovieService;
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
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Slf4j
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public ResponseEntity<List<MovieDTO>> getAllActiveMovies() {
        log.info("Fetching all active movies");
        return ResponseEntity.ok(movieService.getAllActiveMovies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieDTO> getMovieById(@PathVariable UUID id) {
        log.info("Fetching movie by id: {}", id);
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping("/search/title")
    public ResponseEntity<List<MovieDTO>> searchByTitle(@RequestParam String title) {
        log.info("Searching movies by title: {}", title);
        return ResponseEntity.ok(movieService.searchMoviesByTitle(title));
    }

    @GetMapping("/search/genre")
    public ResponseEntity<List<MovieDTO>> searchByGenre(@RequestParam String genre) {
        log.info("Searching movies by genre: {}", genre);
        return ResponseEntity.ok(movieService.searchMoviesByGenre(genre));
    }

    @GetMapping("/top-rated")
    public ResponseEntity<List<MovieDTO>> getTopRatedMovies(@RequestParam(defaultValue = "4.0") Double minRating) {
        log.info("Fetching top rated movies with rating >= {}", minRating);
        return ResponseEntity.ok(movieService.getTopRatedMovies(minRating));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<MovieDTO> createMovie(@Valid @RequestBody MovieDTO movieDTO) {
        log.info("Creating new movie: {}", movieDTO.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(movieDTO));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<MovieDTO> updateMovie(@PathVariable UUID id, @Valid @RequestBody MovieDTO movieDTO) {
        log.info("Updating movie with id: {}", id);
        return ResponseEntity.ok(movieService.updateMovie(id, movieDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteMovie(@PathVariable UUID id) {
        log.info("Deleting movie with id: {}", id);
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
