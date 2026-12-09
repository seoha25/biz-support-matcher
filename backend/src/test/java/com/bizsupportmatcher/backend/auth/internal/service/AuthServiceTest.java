package com.bizsupportmatcher.backend.auth.internal.service;

import com.bizsupportmatcher.backend.auth.internal.dto.SignupRequest;
import com.bizsupportmatcher.backend.auth.internal.dto.SignupResponse;
import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.user.CreatedUser;
import com.bizsupportmatcher.backend.user.UserApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserApi userApi;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void signup_Success() {

        // given
        SignupRequest request = new SignupRequest(
                "test@example.com",
                "test1234!",
                "홍길동"
        );

        String encodedPassword = "encodedPassword";

        LocalDateTime createdAt = LocalDateTime.of(
                2026, 12, 8, 10, 0
        );

        CreatedUser createdUser = new CreatedUser(
                1L,
                request.email(),
                request.username(),
                createdAt
        );

        when(userApi.existsByEmail(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn(encodedPassword);

        when(userApi.createUser(
                request.email(),
                encodedPassword,
                request.username()
        )).thenReturn(createdUser);

        // when
        SignupResponse result = authService.signup(request);

        // then
        assertThat(result.userId()).isEqualTo(1L);
        assertThat(result.email()).isEqualTo(request.email());
        assertThat(result.username()).isEqualTo(request.username());
        assertThat(result.createdAt()).isEqualTo(createdAt);

        verify(userApi).existsByEmail(request.email());

        verify(passwordEncoder).encode(request.password());

        verify(userApi).createUser(
                request.email(),
                encodedPassword,
                request.username()
        );
    }

    @Test
    void signup_DuplicateEmail() {

        // given
        SignupRequest request = new SignupRequest(
                "test@example.com",
                "test1234!",
                "홍길동"
        );

        when(userApi.existsByEmail(request.email()))
                .thenReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.DUPLICATE_EMAIL)
                )
                .hasMessage(ErrorCode.DUPLICATE_EMAIL.getMessage());

        verify(userApi).existsByEmail(request.email());

        verifyNoInteractions(passwordEncoder);

        verify(userApi, never()).createUser(
                any(),
                any(),
                any()
        );
    }

    @Test
    void signup_PasswordTooLong() {

        // given
        SignupRequest request = new SignupRequest(
                "test@example.com",
                "가".repeat(25),
                "홍길동"
        );

        when(userApi.existsByEmail(request.email()))
                .thenReturn(false);

        // when & then
        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.PASSWORD_TOO_LONG)
                )
                .hasMessage(ErrorCode.PASSWORD_TOO_LONG.getMessage());

        verify(userApi).existsByEmail(request.email());

        verifyNoInteractions(passwordEncoder);

        verify(userApi, never()).createUser(
                any(),
                any(),
                any()
        );
    }
}