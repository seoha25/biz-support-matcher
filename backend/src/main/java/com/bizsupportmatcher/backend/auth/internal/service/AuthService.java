package com.bizsupportmatcher.backend.auth.internal.service;

import com.bizsupportmatcher.backend.auth.internal.dto.SignupRequest;
import com.bizsupportmatcher.backend.auth.internal.dto.SignupResponse;
import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.user.CreatedUser;
import com.bizsupportmatcher.backend.user.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserApi userApi;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignupResponse signup(SignupRequest request) {

        if (userApi.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_LONG);
        }

        String encodedPassword =
                passwordEncoder.encode(request.password());

        CreatedUser createdUser = userApi.createUser(
                request.email(),
                encodedPassword,
                request.username()
        );

        return new SignupResponse(
                createdUser.userId(),
                createdUser.email(),
                createdUser.username(),
                createdUser.createdAt()
        );
    }
}