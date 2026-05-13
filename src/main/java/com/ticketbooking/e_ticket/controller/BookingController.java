package com.ticketbooking.e_ticket.controller;

import com.ticketbooking.e_ticket.dto.BookingDTO;
import com.ticketbooking.e_ticket.dto.CreateBookingRequest;
import com.ticketbooking.e_ticket.dto.BookingConfirmationResponse;
import com.ticketbooking.e_ticket.exception.AuthenticationException;
import com.ticketbooking.e_ticket.service.BookingService;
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
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;
    private final JwtProvider jwtProvider;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingConfirmationResponse> createBooking(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateBookingRequest request) {
        log.info("Creating booking for {} seats", request.getNumberOfSeats());
        String jwtToken = token != null && token.startsWith("Bearer ") ? token.substring(7) : token;
        UUID userId = jwtProvider.getUserIdFromToken(jwtToken);
        if (userId == null) {
            throw new AuthenticationException("Invalid authorization token");
        }
        BookingConfirmationResponse response = bookingService.createBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingDTO> getBookingById(@PathVariable UUID id) {
        log.info("Fetching booking with id: {}", id);
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @GetMapping("/reference/{reference}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingDTO> getBookingByReference(@PathVariable String reference) {
        log.info("Fetching booking with reference: {}", reference);
        return ResponseEntity.ok(bookingService.getBookingByReference(reference));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<BookingDTO>> getUserBookings(@PathVariable UUID userId) {
        log.info("Fetching bookings for user: {}", userId);
        return ResponseEntity.ok(bookingService.getUserBookings(userId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        log.info("Updating booking {} status to: {}", id, status);
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Void> cancelBooking(@PathVariable UUID id) {
        log.info("Cancelling booking with id: {}", id);
        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }
}
