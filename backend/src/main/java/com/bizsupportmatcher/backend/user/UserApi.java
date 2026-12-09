package com.bizsupportmatcher.backend.user;

public interface UserApi {

    boolean existsByEmail(String email);

    CreatedUser createUser(
            String email,
            String encodedPassword,
            String username
    );
}