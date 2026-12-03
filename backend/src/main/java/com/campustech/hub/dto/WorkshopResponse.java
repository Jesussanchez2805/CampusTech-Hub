package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import java.time.LocalDateTime;

/**
 * Public workshop representation including real-time seat availability.
 */
public record WorkshopResponse(
        Long id,
        String title,
        String description,
        String mentorName,
        String category,
        LocalDateTime eventDateTime,
        Integer maxCapacity,
        long occupiedSpots,
        long availableSpots,
        WorkshopStatus status,
        LocalDateTime createdAt) {
}
