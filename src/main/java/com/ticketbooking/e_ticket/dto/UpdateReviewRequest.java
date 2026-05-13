package com.ticketbooking.e_ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update a review")
public class UpdateReviewRequest {
    @Schema(example = "4")
    private Integer rating;
    @Schema(example = "Still good after rewatching")
    private String comment;
}
