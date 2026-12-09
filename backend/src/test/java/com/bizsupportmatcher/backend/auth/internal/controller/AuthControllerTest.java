package com.bizsupportmatcher.backend.auth.internal.controller;

import com.bizsupportmatcher.backend.auth.internal.dto.SignupRequest;
import com.bizsupportmatcher.backend.auth.internal.dto.SignupResponse;
import com.bizsupportmatcher.backend.auth.internal.service.AuthService;
import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.global.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void signup_Success() throws Exception {

        // given
        SignupResponse response = new SignupResponse(
                1L,
                "test@example.com",
                "홍길동",
                LocalDateTime.of(2026, 12, 8, 10, 0)
        );

        when(authService.signup(any(SignupRequest.class)))
                .thenReturn(response);

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "test1234!",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.username").value("홍길동"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(authService).signup(any(SignupRequest.class));
    }

    @Test
    void signup_BlankEmail() throws Exception {

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "",
                                    "password": "test1234!",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_InvalidEmail() throws Exception {

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invalid-email",
                                    "password": "test1234!",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_BlankPassword() throws Exception {

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_ShortPassword() throws Exception {

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "1234",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_BlankUsername() throws Exception {

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "test1234!",
                                    "username": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_UsernameTooLong() throws Exception {

        // given
        String username = "가".repeat(51);

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "test1234!",
                                    "username": "%s"
                                }
                                """.formatted(username)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"))
                .andExpect(jsonPath("$.message")
                        .value("입력값이 올바르지 않습니다."));

        verifyNoInteractions(authService);
    }

    @Test
    void signup_DuplicateEmail() throws Exception {

        // given
        when(authService.signup(any(SignupRequest.class)))
                .thenThrow(
                        new BusinessException(ErrorCode.DUPLICATE_EMAIL)
                );

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "test1234!",
                                    "username": "홍길동"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("AUTH_001"))
                .andExpect(jsonPath("$.message")
                        .value("이미 등록된 이메일입니다."));

        verify(authService).signup(any(SignupRequest.class));
    }

    @Test
    void signup_PasswordTooLong() throws Exception {

        // given
        String password = "가".repeat(25);

        when(authService.signup(any(SignupRequest.class)))
                .thenThrow(
                        new BusinessException(ErrorCode.PASSWORD_TOO_LONG)
                );

        // when & then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "%s",
                                    "username": "홍길동"
                                }
                                """.formatted(password)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AUTH_002"))
                .andExpect(jsonPath("$.message")
                        .value("비밀번호는 72바이트 이하여야 합니다."));

        verify(authService).signup(any(SignupRequest.class));
    }
}