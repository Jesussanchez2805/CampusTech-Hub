package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for updating the operational status of a workshop.
 */
public record WorkshopStatusRequest(
        @NotNull(message = "Status is required")
        WorkshopStatus status) {
}
