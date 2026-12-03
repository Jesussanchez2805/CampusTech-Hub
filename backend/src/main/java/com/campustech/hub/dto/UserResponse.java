package com.campustech.hub.dto;

import com.campustech.hub.model.Role;
import java.time.LocalDateTime;

/**
 * Public user representation without sensitive credential fields.
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        LocalDateTime createdAt) {
}
