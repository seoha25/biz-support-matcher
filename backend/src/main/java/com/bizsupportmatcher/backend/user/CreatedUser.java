package com.bizsupportmatcher.backend.user;

import java.time.LocalDateTime;

public record CreatedUser(

        Long userId,
        String email,
        String username,
        LocalDateTime createdAt

) {
}