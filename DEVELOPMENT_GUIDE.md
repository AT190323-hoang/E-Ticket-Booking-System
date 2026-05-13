# 👨‍💻 E-Ticket System - Development Guide

## 🎯 Feature Structure

Mỗi feature nên theo cấu trúc sau:

```
Feature: Booking Management
├── Controller:     BookingController.java
├── Service:        BookingService.java, BookingServiceImpl.java  
├── Repository:     BookingRepository.java
├── Entity:         Booking.java
├── DTO:            BookingRequest.java, BookingResponse.java
├── Event:          BookingEventPublisher.java (Kafka)
├── Tests:          BookingServiceTest.java, BookingControllerTest.java
└── Migration:      V1__create_bookings_table.sql
```

---

## 📝 Complete Feature Example: Movie Management

### Step 1: Create Entity

**File: `src/main/java/com/ticketbooking/e_ticket/entity/Movie.java`**

```java
package com.ticketbooking.e_ticket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(length = 100)
    private String genre;
    
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    @Column(length = 20)
    private String rating; // G, PG, PG-13, R
    
    @Column(name = "poster_url", length = 500)
    private String posterUrl;
    
    @Column(name = "release_date")
    private LocalDate releaseDate;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### Step 2: Create Repository

**File: `src/main/java/com/ticketbooking/e_ticket/repository/MovieRepository.java`**

```java
package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByGenre(String genre);
    
    List<Movie> findByTitleContainingIgnoreCase(String title);
    
    Page<Movie> findAll(Pageable pageable);
    
    @Query("SELECT m FROM Movie m WHERE m.genre = :genre ORDER BY m.title ASC")
    List<Movie> findMoviesByGenreCustom(@Param("genre") String genre);
}
```

### Step 3: Create DTOs

**File: `src/main/java/com/ticketbooking/e_ticket/dto/MovieRequest.java`**

```java
package com.ticketbooking.e_ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotBlank(message = "Genre is required")
    private String genre;
    
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;
    
    private String rating;
    
    private String posterUrl;
    
    private LocalDate releaseDate;
}
```

**File: `src/main/java/com/ticketbooking/e_ticket/dto/MovieResponse.java`**

```java
package com.ticketbooking.e_ticket.dto;

import com.ticketbooking.e_ticket.entity.Movie;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieResponse {
    
    private Long id;
    private String title;
    private String description;
    private String genre;
    private Integer durationMinutes;
    private String rating;
    private String posterUrl;
    private LocalDate releaseDate;
    private LocalDateTime createdAt;
    
    public static MovieResponse fromEntity(Movie movie) {
        return new MovieResponse(
            movie.getId(),
            movie.getTitle(),
            movie.getDescription(),
            movie.getGenre(),
            movie.getDurationMinutes(),
            movie.getRating(),
            movie.getPosterUrl(),
            movie.getReleaseDate(),
            movie.getCreatedAt()
        );
    }
}
```

### Step 4: Create Service Interface

**File: `src/main/java/com/ticketbooking/e_ticket/service/MovieService.java`**

```java
package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.MovieRequest;
import com.ticketbooking.e_ticket.dto.MovieResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MovieService {
    
    Page<MovieResponse> getAllMovies(int page, int size);
    
    MovieResponse getMovieById(Long id);
    
    MovieResponse createMovie(MovieRequest request);
    
    MovieResponse updateMovie(Long id, MovieRequest request);
    
    void deleteMovie(Long id);
    
    List<MovieResponse> searchByTitle(String title);
    
    List<MovieResponse> findByGenre(String genre);
}
```

### Step 5: Create Service Implementation

**File: `src/main/java/com/ticketbooking/e_ticket/service/impl/MovieServiceImpl.java`**

```java
package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.MovieRequest;
import com.ticketbooking.e_ticket.dto.MovieResponse;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.MovieRepository;
import com.ticketbooking.e_ticket.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovieServiceImpl implements MovieService {
    
    private final MovieRepository movieRepository;
    
    @Override
    @Transactional(readOnly = true)
    public Page<MovieResponse> getAllMovies(int page, int size) {
        log.info("Fetching all movies - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return movieRepository.findAll(pageable)
            .map(MovieResponse::fromEntity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        log.info("Fetching movie with id: {}", id);
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return MovieResponse.fromEntity(movie);
    }
    
    @Override
    public MovieResponse createMovie(MovieRequest request) {
        log.info("Creating movie: {}", request.getTitle());
        
        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setGenre(request.getGenre());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setRating(request.getRating());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setReleaseDate(request.getReleaseDate());
        
        movie = movieRepository.save(movie);
        log.info("Movie created successfully with id: {}", movie.getId());
        
        return MovieResponse.fromEntity(movie);
    }
    
    @Override
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        log.info("Updating movie with id: {}", id);
        
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setGenre(request.getGenre());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setRating(request.getRating());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setReleaseDate(request.getReleaseDate());
        
        movie = movieRepository.save(movie);
        log.info("Movie updated successfully with id: {}", movie.getId());
        
        return MovieResponse.fromEntity(movie);
    }
    
    @Override
    public void deleteMovie(Long id) {
        log.info("Deleting movie with id: {}", id);
        
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id: " + id);
        }
        
        movieRepository.deleteById(id);
        log.info("Movie deleted successfully with id: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> searchByTitle(String title) {
        log.info("Searching movies by title: {}", title);
        return movieRepository.findByTitleContainingIgnoreCase(title)
            .stream()
            .map(MovieResponse::fromEntity)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> findByGenre(String genre) {
        log.info("Finding movies by genre: {}", genre);
        return movieRepository.findByGenre(genre)
            .stream()
            .map(MovieResponse::fromEntity)
            .collect(Collectors.toList());
    }
}
```

### Step 6: Create Controller

**File: `src/main/java/com/ticketbooking/e_ticket/controller/MovieController.java`**

```java
package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.MovieRequest;
import com.ticketbooking.e_ticket.dto.MovieResponse;
import com.ticketbooking.e_ticket.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {
    
    private final MovieService movieService;
    
    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieve paginated list of movies")
    public ResponseEntity<Page<MovieResponse>> getAllMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /movies - page: {}, size: {}", page, size);
        return ResponseEntity.ok(movieService.getAllMovies(page, size));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        log.info("GET /movies/{} ", id);
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    
    @PostMapping
    @Operation(summary = "Create new movie")
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody MovieRequest request) {
        log.info("POST /movies - title: {}", request.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(movieService.createMovie(request));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update movie")
    public ResponseEntity<MovieResponse> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequest request) {
        log.info("PUT /movies/{} - title: {}", id, request.getTitle());
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete movie")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        log.info("DELETE /movies/{}", id);
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search movies by title")
    public ResponseEntity<List<MovieResponse>> searchMovies(@RequestParam String title) {
        log.info("GET /movies/search - title: {}", title);
        return ResponseEntity.ok(movieService.searchByTitle(title));
    }
    
    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get movies by genre")
    public ResponseEntity<List<MovieResponse>> getMoviesByGenre(@PathVariable String genre) {
        log.info("GET /movies/genre/{}", genre);
        return ResponseEntity.ok(movieService.findByGenre(genre));
    }
}
```

### Step 7: Create Exception Handlers

**File: `src/main/java/com/ticketbooking/e_ticket/exception/ResourceNotFoundException.java`**

```java
package com.ticketbooking.e_ticket.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

**File: `src/main/java/com/ticketbooking/e_ticket/exception/ErrorResponse.java`**

```java
package com.ticketbooking.e_ticket.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private String code;
    private String message;
    private Object details;
    private long timestamp = System.currentTimeMillis();
}
```

**File: `src/main/java/com/ticketbooking/e_ticket/exception/GlobalExceptionHandler.java`**

```java
package com.ticketbooking.e_ticket.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("NOT_FOUND", ex.getMessage(), null));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        log.warn("Validation error: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("VALIDATION_ERROR", "Validation failed", errors));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred", null));
    }
}
```

### Step 8: Create Kafka Event Publisher

**File: `src/main/java/com/ticketbooking/e_ticket/event/MovieEventPublisher.java`**

```java
package com.ticketbooking.e_ticket.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class MovieEventPublisher {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String TOPIC = "movie-events";
    
    public void publishMovieCreatedEvent(Long movieId, String title) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "MOVIE_CREATED");
        event.put("movieId", movieId);
        event.put("title", title);
        event.put("timestamp", LocalDateTime.now());
        
        log.info("Publishing MOVIE_CREATED event for movie: {}", movieId);
        kafkaTemplate.send(TOPIC, String.valueOf(movieId), event);
    }
    
    public void publishMovieUpdatedEvent(Long movieId, String title) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "MOVIE_UPDATED");
        event.put("movieId", movieId);
        event.put("title", title);
        event.put("timestamp", LocalDateTime.now());
        
        log.info("Publishing MOVIE_UPDATED event for movie: {}", movieId);
        kafkaTemplate.send(TOPIC, String.valueOf(movieId), event);
    }
    
    public void publishMovieDeletedEvent(Long movieId) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "MOVIE_DELETED");
        event.put("movieId", movieId);
        event.put("timestamp", LocalDateTime.now());
        
        log.info("Publishing MOVIE_DELETED event for movie: {}", movieId);
        kafkaTemplate.send(TOPIC, String.valueOf(movieId), event);
    }
}
```

### Step 9: Update Service to Publish Events

Update `MovieServiceImpl` to publish Kafka events:

```java
// Add to MovieServiceImpl class

private final MovieEventPublisher movieEventPublisher;

@Override
public MovieResponse createMovie(MovieRequest request) {
    log.info("Creating movie: {}", request.getTitle());
    
    Movie movie = new Movie();
    movie.setTitle(request.getTitle());
    // ... other fields ...
    
    movie = movieRepository.save(movie);
    log.info("Movie created successfully with id: {}", movie.getId());
    
    // Publish Kafka event
    movieEventPublisher.publishMovieCreatedEvent(movie.getId(), movie.getTitle());
    
    return MovieResponse.fromEntity(movie);
}

@Override
public MovieResponse updateMovie(Long id, MovieRequest request) {
    log.info("Updating movie with id: {}", id);
    
    Movie movie = movieRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
    
    // ... update fields ...
    
    movie = movieRepository.save(movie);
    log.info("Movie updated successfully with id: {}", movie.getId());
    
    // Publish Kafka event
    movieEventPublisher.publishMovieUpdatedEvent(movie.getId(), movie.getTitle());
    
    return MovieResponse.fromEntity(movie);
}

@Override
public void deleteMovie(Long id) {
    log.info("Deleting movie with id: {}", id);
    
    if (!movieRepository.existsById(id)) {
        throw new ResourceNotFoundException("Movie not found with id: " + id);
    }
    
    movieRepository.deleteById(id);
    log.info("Movie deleted successfully with id: {}", id);
    
    // Publish Kafka event
    movieEventPublisher.publishMovieDeletedEvent(id);
}
```

### Step 10: Create Consumer (Optional)

**File: `src/main/java/com/ticketbooking/e_ticket/event/MovieEventConsumer.java`**

```java
package com.ticketbooking.e_ticket.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class MovieEventConsumer {
    
    @KafkaListener(topics = "movie-events", groupId = "e-ticket-group")
    public void consumeMovieEvent(Map<String, Object> event) {
        log.info("Received movie event: {}", event);
        
        String eventType = (String) event.get("eventType");
        switch (eventType) {
            case "MOVIE_CREATED":
                handleMovieCreated(event);
                break;
            case "MOVIE_UPDATED":
                handleMovieUpdated(event);
                break;
            case "MOVIE_DELETED":
                handleMovieDeleted(event);
                break;
            default:
                log.warn("Unknown event type: {}", eventType);
        }
    }
    
    private void handleMovieCreated(Map<String, Object> event) {
        log.info("Movie created: {}", event.get("title"));
        // Business logic: send notification, update cache, etc.
    }
    
    private void handleMovieUpdated(Map<String, Object> event) {
        log.info("Movie updated: {}", event.get("title"));
        // Business logic: invalidate cache, send notification, etc.
    }
    
    private void handleMovieDeleted(Map<String, Object> event) {
        log.info("Movie deleted: {}", event.get("movieId"));
        // Business logic: cleanup cache, send notification, etc.
    }
}
```

### Step 11: Create Unit Tests

**File: `src/test/java/com/ticketbooking/e_ticket/service/MovieServiceTest.java`**

```java
package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.MovieRequest;
import com.ticketbooking.e_ticket.dto.MovieResponse;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.MovieRepository;
import com.ticketbooking.e_ticket.service.impl.MovieServiceImpl;
import com.ticketbooking.e_ticket.event.MovieEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private MovieEventPublisher movieEventPublisher;
    
    @InjectMocks
    private MovieServiceImpl movieService;
    
    private Movie testMovie;
    private MovieRequest testRequest;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Avatar");
        testMovie.setGenre("Sci-Fi");
        testMovie.setDurationMinutes(162);
        
        testRequest = new MovieRequest();
        testRequest.setTitle("Avatar");
        testRequest.setGenre("Sci-Fi");
        testRequest.setDurationMinutes(162);
    }
    
    @Test
    void testGetMovieById_Success() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        MovieResponse response = movieService.getMovieById(1L);
        
        assertNotNull(response);
        assertEquals("Avatar", response.getTitle());
        verify(movieRepository).findById(1L);
    }
    
    @Test
    void testGetMovieById_NotFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () ->
            movieService.getMovieById(1L));
    }
    
    @Test
    void testCreateMovie_Success() {
        when(movieRepository.save(any())).thenReturn(testMovie);
        
        MovieResponse response = movieService.createMovie(testRequest);
        
        assertNotNull(response);
        assertEquals("Avatar", response.getTitle());
        verify(movieRepository).save(any());
        verify(movieEventPublisher).publishMovieCreatedEvent(testMovie.getId(), testMovie.getTitle());
    }
    
    @Test
    void testDeleteMovie_Success() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        
        assertDoesNotThrow(() -> movieService.deleteMovie(1L));
        
        verify(movieRepository).deleteById(1L);
        verify(movieEventPublisher).publishMovieDeletedEvent(1L);
    }
    
    @Test
    void testDeleteMovie_NotFound() {
        when(movieRepository.existsById(1L)).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, () ->
            movieService.deleteMovie(1L));
    }
}
```

### Step 12: Create Database Migration

**File: `src/main/resources/db/migration/V1__create_movies_table.sql`**

```sql
CREATE TABLE IF NOT EXISTS movies (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    genre VARCHAR(100),
    duration_minutes INTEGER,
    rating VARCHAR(20),
    poster_url VARCHAR(500),
    release_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_movies_genre ON movies(genre);
CREATE INDEX idx_movies_title ON movies(title);
```

---

## 🏗️ Best Practices

### 1. Entity Relationships

```java
// Use @ManyToOne, @OneToMany, @ManyToMany
@Entity
public class Booking {
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<BookingItem> items;
}
```

### 2. Kafka Configuration

```java
// src/main/java/com/ticketbooking/e_ticket/config/KafkaConfig.java
@Configuration
public class KafkaConfig {
    
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfigs());
    }
    
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
    
    private Map<String, Object> producerConfigs() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return props;
    }
}
```

### 3. Event-Driven Architecture

```
Entity Change → Service → Event Publisher → Kafka Topic
                                               ↓
                          Event Consumer → Business Logic
```

### 4. Naming Conventions

```
Service:       XxxService (interface)
Implementation: XxxServiceImpl
Controller:    XxxController
Repository:    XxxRepository
Entity:        Xxx (singular)
DTO Request:   XxxRequest
DTO Response:  XxxResponse
Event:         XxxEvent or XxxEventPublisher
```

### 5. Transactions

```java
@Service
@Transactional
public class MovieServiceImpl {
    
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        // Read operation
    }
    
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        // Write operation
    }
}
```

---

## 🧪 Testing Strategy

| Layer | Tools | Example |
|-------|-------|---------|
| Unit | Mockito, JUnit 5 | Service tests |
| Integration | @SpringBootTest, H2 | Repository tests |
| End-to-End | TestContainers | Kafka consumer tests |

---

## 🔄 Git Workflow

```bash
# Create feature branch
git checkout -b feature/add-movie-management

# Make changes and test
mvn test

# Commit
git commit -m "feat: add movie management"

# Push
git push origin feature/add-movie-management

# Create PR on GitHub
```

---

**Last Updated:** May 2026  
**Version:** 1.0
