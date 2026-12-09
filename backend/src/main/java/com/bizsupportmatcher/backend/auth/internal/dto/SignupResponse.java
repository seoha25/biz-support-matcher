package com.bizsupportmatcher.backend.auth.internal.dto;

import java.time.LocalDateTime;

public record SignupResponse(

        Long userId,
        String email,
        String username,
        LocalDateTime createdAt

) {
}