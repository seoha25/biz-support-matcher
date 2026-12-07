package com.bizsupportmatcher.backend.user.internal.controller;

import com.bizsupportmatcher.backend.user.internal.dto.UserResponse;
import com.bizsupportmatcher.backend.user.internal.dto.UserUpdateRequest;
import com.bizsupportmatcher.backend.user.internal.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Profile("local")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }

    @PatchMapping("/{userId}")
    public UserResponse updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return userService.updateUser(userId, request);
    }
}