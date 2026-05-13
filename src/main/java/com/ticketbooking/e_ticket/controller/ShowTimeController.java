package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.ShowTimeDTO;
import com.ticketbooking.e_ticket.service.ShowTimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/showtimes")
@RequiredArgsConstructor
@Slf4j
public class ShowTimeController {

    private final ShowTimeService showTimeService;

    @GetMapping("/{id}")
    public ResponseEntity<ShowTimeDTO> getShowTimeById(@PathVariable UUID id) {
        log.info("Fetching showtime with id: {}", id);
        return ResponseEntity.ok(showTimeService.getShowTimeById(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowTimeDTO>> getShowTimesByMovie(@PathVariable UUID movieId) {
        log.info("Fetching showtimes for movie: {}", movieId);
        return ResponseEntity.ok(showTimeService.getShowTimesByMovie(movieId));
    }

    @GetMapping("/theater/{theaterId}")
    public ResponseEntity<List<ShowTimeDTO>> getShowTimesByTheater(@PathVariable UUID theaterId) {
        log.info("Fetching showtimes for theater: {}", theaterId);
        return ResponseEntity.ok(showTimeService.getShowTimesByTheater(theaterId));
    }

    @GetMapping("/upcoming/{theaterId}")
    public ResponseEntity<List<ShowTimeDTO>> getUpcomingShowTimes(@PathVariable UUID theaterId) {
        log.info("Fetching upcoming showtimes for theater: {}", theaterId);
        return ResponseEntity.ok(showTimeService.getUpcomingShowTimes(theaterId));
    }

    @GetMapping("/range")
    public ResponseEntity<List<ShowTimeDTO>> getShowTimesByDateRange(
            @RequestParam UUID movieId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        log.info("Fetching showtimes for movie {} between {} and {}", movieId, from, to);
        return ResponseEntity.ok(showTimeService.getShowTimesByDateRange(movieId, from, to));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ShowTimeDTO> createShowTime(@Valid @RequestBody ShowTimeDTO showTimeDTO) {
        log.info("Creating new showtime");
        return ResponseEntity.status(HttpStatus.CREATED).body(showTimeService.createShowTime(showTimeDTO));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ShowTimeDTO> updateShowTime(@PathVariable UUID id, @Valid @RequestBody ShowTimeDTO showTimeDTO) {
        log.info("Updating showtime with id: {}", id);
        return ResponseEntity.ok(showTimeService.updateShowTime(id, showTimeDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteShowTime(@PathVariable UUID id) {
        log.info("Deleting showtime with id: {}", id);
        showTimeService.deleteShowTime(id);
        return ResponseEntity.noContent().build();
    }
}
