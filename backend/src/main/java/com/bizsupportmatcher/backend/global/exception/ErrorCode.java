package com.bizsupportmatcher.backend.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    DUPLICATE_EMAIL(
            HttpStatus.CONFLICT,
            "AUTH_001",
            "이미 등록된 이메일입니다."
    ),

    PASSWORD_TOO_LONG(
            HttpStatus.BAD_REQUEST,
            "AUTH_002",
            "비밀번호는 72바이트 이하여야 합니다."
    ),

    INVALID_INPUT(
            HttpStatus.BAD_REQUEST,
            "COMMON_001",
            "입력값이 올바르지 않습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}