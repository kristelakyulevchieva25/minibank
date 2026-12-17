package com.minibank.minibank.dto;

import com.minibank.minibank.entity.Role;
import com.minibank.minibank.entity.User;

import java.time.Instant;

/**
 * The user data that is sent to the client. It never contains the password hash.
 */
public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
