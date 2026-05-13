package com.ticketbooking.e_ticket.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String eventType; // review.created, review.updated, review.deleted
    private UUID reviewId;
    private UUID movieId;
    private String movieTitle;
    private UUID userId;
    private String userName;
    private Integer rating;
    private String comment;
    private LocalDateTime eventTimestamp;
}
