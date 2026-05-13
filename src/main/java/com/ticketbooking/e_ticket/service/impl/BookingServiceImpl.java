package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.BookingDTO;
import com.ticketbooking.e_ticket.dto.CreateBookingRequest;
import com.ticketbooking.e_ticket.dto.BookingConfirmationResponse;
import com.ticketbooking.e_ticket.entity.Booking;
import com.ticketbooking.e_ticket.entity.User;
import com.ticketbooking.e_ticket.entity.ShowTime;
import com.ticketbooking.e_ticket.event.BookingEvent;
import com.ticketbooking.e_ticket.exception.BookingException;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.BookingRepository;
import com.ticketbooking.e_ticket.repository.UserRepository;
import com.ticketbooking.e_ticket.repository.ShowTimeRepository;
import com.ticketbooking.e_ticket.service.BookingService;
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
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ShowTimeRepository showTimeRepository;
    private final KafkaTemplate<String, BookingEvent> kafkaTemplate;

    private static final String BOOKING_TOPIC = "booking-events";

    @Override
    public BookingDTO getBookingById(UUID id) {
        log.debug("Fetching booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return convertToDTO(booking);
    }

    @Override
    public BookingDTO getBookingByReference(String bookingReference) {
        log.debug("Fetching booking by reference: {}", bookingReference);
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with reference: " + bookingReference));
        return convertToDTO(booking);
    }

    @Override
    public List<BookingDTO> getUserBookings(UUID userId) {
        log.debug("Fetching bookings for user: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return bookingRepository.findUserBookingHistory(user)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingConfirmationResponse createBooking(UUID userId, CreateBookingRequest request) {
        log.info("Creating booking for user {} with {} seats", userId, request.getNumberOfSeats());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        ShowTime showTime = showTimeRepository.findById(request.getShowTimeId())
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime not found"));

        // Validate seat availability
        if (showTime.getAvailableSeats() < request.getNumberOfSeats()) {
            throw new BookingException("Not enough available seats. Available: " + showTime.getAvailableSeats());
        }

        // Create booking
        String bookingReference = generateBookingReference();
        Double totalPrice = showTime.getTicketPrice() * request.getNumberOfSeats();

        Booking booking = Booking.builder()
                .bookingReference(bookingReference)
                .user(user)
                .showTime(showTime)
                .numberOfSeats(request.getNumberOfSeats())
                .totalPrice(totalPrice)
                .status(Booking.BookingStatus.PENDING)
                .specialRequest(request.getSpecialRequest())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // Update available seats
        showTime.setAvailableSeats(showTime.getAvailableSeats() - request.getNumberOfSeats());
        showTimeRepository.save(showTime);

        // Publish booking event to Kafka
        publishBookingEvent(savedBooking, "booking.created");

        log.info("Booking created successfully with reference: {}", bookingReference);

        return BookingConfirmationResponse.builder()
                .bookingReference(bookingReference)
                .totalPrice(totalPrice)
                .numberOfSeats(request.getNumberOfSeats())
                .message("Booking created successfully. Please proceed to payment.")
                .build();
    }

    @Override
    @Transactional
    public BookingDTO updateBookingStatus(UUID id, String status) {
        log.info("Updating booking {} status to: {}", id, status);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        booking.setStatus(Booking.BookingStatus.valueOf(status));
        Booking updatedBooking = bookingRepository.save(booking);

        // Publish booking status update event
        publishBookingEvent(updatedBooking, "booking." + status.toLowerCase());

        return convertToDTO(updatedBooking);
    }

    @Override
    @Transactional
    public void cancelBooking(UUID id) {
        log.info("Cancelling booking with id: {}", id);
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getStatus() == Booking.BookingStatus.COMPLETED) {
            throw new BookingException("Cannot cancel completed booking");
        }

        // Release seats back
        ShowTime showTime = booking.getShowTime();
        showTime.setAvailableSeats(showTime.getAvailableSeats() + booking.getNumberOfSeats());
        showTimeRepository.save(showTime);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Publish booking cancelled event
        publishBookingEvent(booking, "booking.cancelled");

        log.info("Booking cancelled successfully with reference: {}", booking.getBookingReference());
    }

    @Override
    public List<BookingDTO> getExpiredPendingBookings() {
        log.debug("Fetching expired pending bookings");
        LocalDateTime expirationTime = LocalDateTime.now().minusMinutes(15);
        return bookingRepository.findExpiredPendingBookings(expirationTime)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private void publishBookingEvent(Booking booking, String eventType) {
        try {
            BookingEvent event = BookingEvent.builder()
                    .eventType(eventType)
                    .bookingId(booking.getId())
                    .bookingReference(booking.getBookingReference())
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .showTimeId(booking.getShowTime().getId())
                    .movieId(booking.getShowTime().getMovie().getId())
                    .movieTitle(booking.getShowTime().getMovie().getTitle())
                    .numberOfSeats(booking.getNumberOfSeats())
                    .totalPrice(booking.getTotalPrice())
                    .bookingStatus(booking.getStatus().toString())
                    .eventTimestamp(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(BOOKING_TOPIC, booking.getBookingReference(), event);
            log.info("Booking event published: {} for booking {}", eventType, booking.getBookingReference());
        } catch (Exception e) {
            log.error("Failed to publish booking event", e);
            // Don't fail the booking if event publishing fails
        }
    }

    private String generateBookingReference() {
        return "BK" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private BookingDTO convertToDTO(Booking booking) {
        return BookingDTO.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .numberOfSeats(booking.getNumberOfSeats())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus().toString())
                .specialRequest(booking.getSpecialRequest())
                .build();
    }
}
