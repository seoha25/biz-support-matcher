package com.bizsupportmatcher.backend.reference.internal.dto;

import com.bizsupportmatcher.backend.reference.internal.domain.TargetType;

public record TargetTypeResponse(
        Byte targetTypeId,
        String code,
        String name
) {
    public static TargetTypeResponse from(TargetType targetType) {
        return new TargetTypeResponse(
                targetType.getTargetTypeId(),
                targetType.getCode(),
                targetType.getName()
        );
    }
}