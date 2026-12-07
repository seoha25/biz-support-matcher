package com.bizsupportmatcher.backend.user.internal.dto;

import com.bizsupportmatcher.backend.user.internal.domain.User;
import com.bizsupportmatcher.backend.user.internal.domain.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        Long userId,
        String email,
        String username,
        UserStatus status,
        LocalDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getEmail(),
                user.getUsername(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}