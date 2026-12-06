package com.bizsupportmatcher.backend.reference.internal.dto;

import com.bizsupportmatcher.backend.reference.internal.domain.SupportCategory;

public record SupportCategoryResponse(
        Byte supportCategoryId,
        String code,
        String name
) {
    public static SupportCategoryResponse from(SupportCategory supportCategory) {
        return new SupportCategoryResponse(
                supportCategory.getSupportCategoryId(),
                supportCategory.getCode(),
                supportCategory.getName()
        );
    }
}