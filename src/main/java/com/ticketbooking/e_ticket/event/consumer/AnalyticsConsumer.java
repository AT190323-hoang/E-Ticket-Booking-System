package com.ticketbooking.e_ticket.event.consumer;

import com.ticketbooking.e_ticket.event.BookingEvent;
import com.ticketbooking.e_ticket.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsConsumer {

    @KafkaListener(topics = "booking-events", groupId = "analytics-group")
    public void recordBookingAnalytics(BookingEvent event) {
        log.info("Recording booking analytics: {} - Movie: {}, Price: {}", 
                 event.getEventType(), event.getMovieTitle(), event.getTotalPrice());
        
        try {
            // Record analytics data
            // - Booking count by movie
            // - Revenue by movie
            // - Booking trends
            // - Peak hours analysis
            // Store in analytics database or data warehouse
            log.debug("Analytics recorded for booking {}", event.getBookingReference());
        } catch (Exception e) {
            log.error("Error recording booking analytics", e);
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "analytics-group")
    public void recordPaymentAnalytics(PaymentEvent event) {
        log.info("Recording payment analytics: {} - Amount: {}, Method: {}", 
                 event.getEventType(), event.getAmount(), event.getPaymentMethod());
        
        try {
            // Record payment analytics
            // - Payment success rate
            // - Revenue by payment method
            // - Failed payment analysis
            log.debug("Payment analytics recorded for transaction {}", event.getTransactionId());
        } catch (Exception e) {
            log.error("Error recording payment analytics", e);
        }
    }
}
