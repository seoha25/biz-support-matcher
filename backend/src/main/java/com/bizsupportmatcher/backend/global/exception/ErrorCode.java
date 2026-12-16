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
    ),

    BUSINESS_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "BUSINESS_001",
            "이미 등록된 사업체가 존재합니다."
    ),

    BUSINESS_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "BUSINESS_002",
            "등록된 사업체가 존재하지 않습니다."
    ),

    INVALID_REGION(
            HttpStatus.BAD_REQUEST,
            "BUSINESS_003",
            "유효하지 않은 지역입니다."
    ),

    INVALID_SUPPORT_CATEGORY(
            HttpStatus.BAD_REQUEST,
            "BUSINESS_004",
            "유효하지 않은 관심 지원 분야가 포함되어 있습니다."
    ),

    INVALID_TARGET_TYPE(
            HttpStatus.BAD_REQUEST,
            "BUSINESS_005",
            "유효하지 않은 지원 대상이 포함되어 있습니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;
}