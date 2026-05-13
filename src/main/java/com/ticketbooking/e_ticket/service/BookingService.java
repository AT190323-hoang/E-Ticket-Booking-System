package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.BookingDTO;
import com.ticketbooking.e_ticket.dto.CreateBookingRequest;
import com.ticketbooking.e_ticket.dto.BookingConfirmationResponse;
import java.util.List;
import java.util.UUID;

public interface BookingService {
    BookingDTO getBookingById(UUID id);
    BookingDTO getBookingByReference(String bookingReference);
    List<BookingDTO> getUserBookings(UUID userId);
    BookingConfirmationResponse createBooking(UUID userId, CreateBookingRequest request);
    BookingDTO updateBookingStatus(UUID id, String status);
    void cancelBooking(UUID id);
    List<BookingDTO> getExpiredPendingBookings();
}
