package com.campustech.hub.dto;

import java.time.LocalDateTime;

public record WorkshopAttendeeResponse(
        Long enrollmentId,
        Long userId,
        String userName,
        String userEmail,
        LocalDateTime enrolledAt) {
}
