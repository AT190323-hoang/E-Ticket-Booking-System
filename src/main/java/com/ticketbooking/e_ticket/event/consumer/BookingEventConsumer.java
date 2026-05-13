package com.ticketbooking.e_ticket.event.consumer;

import com.ticketbooking.e_ticket.event.BookingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    @KafkaListener(topics = "booking-events", groupId = "booking-service-group")
    public void handleBookingEvent(BookingEvent event) {
        log.info("Processing booking event: {} for booking {}", 
                 event.getEventType(), event.getBookingReference());
        
        try {
            switch (event.getEventType()) {
                case "booking.created":
                    handleBookingCreated(event);
                    break;
                case "booking.confirmed":
                    handleBookingConfirmed(event);
                    break;
                case "booking.cancelled":
                    handleBookingCancelled(event);
                    break;
                default:
                    log.warn("Unknown booking event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing booking event", e);
        }
    }

    private void handleBookingCreated(BookingEvent event) {
        log.info("Booking created - Reference: {}, User: {}, Seats: {}", 
                 event.getBookingReference(), event.getUserEmail(), event.getNumberOfSeats());
        // Store booking event in analytics, send notifications, etc.
    }

    private void handleBookingConfirmed(BookingEvent event) {
        log.info("Booking confirmed - Reference: {}, User: {}", 
                 event.getBookingReference(), event.getUserEmail());
        // Confirm booking in database, send confirmation notification
    }

    private void handleBookingCancelled(BookingEvent event) {
        log.info("Booking cancelled - Reference: {}, User: {}", 
                 event.getBookingReference(), event.getUserEmail());
        // Process cancellation, refund, etc.
    }
}
