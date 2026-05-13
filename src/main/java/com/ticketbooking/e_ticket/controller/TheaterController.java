package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.TheaterDTO;
import com.ticketbooking.e_ticket.service.TheaterService;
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
@RequestMapping("/api/v1/theaters")
@RequiredArgsConstructor
@Slf4j
public class TheaterController {

    private final TheaterService theaterService;

    @GetMapping
    public ResponseEntity<List<TheaterDTO>> getAllActiveTheaters() {
        log.info("Fetching all active theaters");
        return ResponseEntity.ok(theaterService.getAllActiveTheaters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheaterDTO> getTheaterById(@PathVariable UUID id) {
        log.info("Fetching theater with id: {}", id);
        return ResponseEntity.ok(theaterService.getTheaterById(id));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<List<TheaterDTO>> getTheatersByCity(@PathVariable String city) {
        log.info("Fetching theaters in city: {}", city);
        return ResponseEntity.ok(theaterService.getTheatersByCity(city));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TheaterDTO>> searchTheatersByName(@RequestParam String name) {
        log.info("Searching theaters by name: {}", name);
        return ResponseEntity.ok(theaterService.searchTheatersByName(name));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TheaterDTO> createTheater(@Valid @RequestBody TheaterDTO theaterDTO) {
        log.info("Creating new theater: {}", theaterDTO.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterService.createTheater(theaterDTO));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TheaterDTO> updateTheater(@PathVariable UUID id, @Valid @RequestBody TheaterDTO theaterDTO) {
        log.info("Updating theater with id: {}", id);
        return ResponseEntity.ok(theaterService.updateTheater(id, theaterDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteTheater(@PathVariable UUID id) {
        log.info("Deleting theater with id: {}", id);
        theaterService.deleteTheater(id);
        return ResponseEntity.noContent().build();
    }
}
