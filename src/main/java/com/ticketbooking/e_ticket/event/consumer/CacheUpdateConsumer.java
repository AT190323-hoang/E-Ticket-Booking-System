package com.ticketbooking.e_ticket.event.consumer;

import com.ticketbooking.e_ticket.event.BookingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CacheUpdateConsumer {

    @KafkaListener(topics = "booking-events", groupId = "cache-update-group")
    public void updateCacheOnBookingEvent(BookingEvent event) {
        log.info("Updating cache for booking event: {}", event.getEventType());
        
        try {
            switch (event.getEventType()) {
                case "booking.created":
                case "booking.cancelled":
                    // Update showtime seat count in Redis cache
                    log.info("Invalidating cache for showtime {} with {} available seats", 
                             event.getShowTimeId(), event.getNumberOfSeats());
                    break;
                default:
                    log.debug("No cache update needed for event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error updating cache", e);
        }
    }
}
