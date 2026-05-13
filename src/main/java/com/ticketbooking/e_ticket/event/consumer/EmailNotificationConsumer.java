package com.ticketbooking.e_ticket.event.consumer;

import com.ticketbooking.e_ticket.event.BookingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationConsumer {

    @KafkaListener(topics = "booking-events", groupId = "email-notification-group")
    public void sendBookingNotification(BookingEvent event) {
        log.info("Sending email notification for booking event: {} to {}", 
                 event.getEventType(), event.getUserEmail());
        
        try {
            switch (event.getEventType()) {
                case "booking.created":
                    sendBookingCreatedEmail(event);
                    break;
                case "booking.confirmed":
                    sendBookingConfirmedEmail(event);
                    break;
                case "booking.cancelled":
                    sendBookingCancelledEmail(event);
                    break;
                default:
                    log.debug("No email action for event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error sending email notification", e);
        }
    }

    private void sendBookingCreatedEmail(BookingEvent event) {
        log.info("Sending booking created email to: {}", event.getUserEmail());
        // TODO: Integrate with email service (SendGrid, AWS SES, etc.)
        // Email content: "Your booking {} is created. Please proceed to payment."
    }

    private void sendBookingConfirmedEmail(BookingEvent event) {
        log.info("Sending booking confirmed email to: {}", event.getUserEmail());
        // TODO: Integrate with email service
        // Email content: "Your booking {} has been confirmed. Movie: {}, Seats: {}"
    }

    private void sendBookingCancelledEmail(BookingEvent event) {
        log.info("Sending booking cancelled email to: {}", event.getUserEmail());
        // TODO: Integrate with email service
        // Email content: "Your booking {} has been cancelled. Refund will be processed within 3-5 business days."
    }
}
