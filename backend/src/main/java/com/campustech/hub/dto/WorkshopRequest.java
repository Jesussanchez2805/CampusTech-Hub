package com.campustech.hub.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Request payload for creating or updating a technical workshop.
 */
public record WorkshopRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Mentor name is required")
        @Size(max = 120, message = "Mentor name must not exceed 120 characters")
        String mentorName,

        @NotBlank(message = "Category is required")
        @Size(max = 80, message = "Category must not exceed 80 characters")
        String category,

        @NotNull(message = "Event date and time is required")
        @Future(message = "Event date and time must be in the future")
        LocalDateTime eventDateTime,

        @NotNull(message = "Max capacity is required")
        @Min(value = 1, message = "Max capacity must be at least 1")
        Integer maxCapacity) {
}
