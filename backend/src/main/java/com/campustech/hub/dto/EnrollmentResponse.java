package com.campustech.hub.dto;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long enrollmentId,
        Long workshopId,
        String workshopTitle,
        String category,
        String mentorName,
        LocalDateTime eventDateTime,
        String workshopStatus,
        LocalDateTime enrolledAt) {
}
