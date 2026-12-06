package com.bizsupportmatcher.backend.reference.internal.dto;

import com.bizsupportmatcher.backend.reference.internal.domain.Region;

public record RegionResponse(
        Short regionId,
        String regionCode,
        String regionName
) {
    public static RegionResponse from(Region region) {
        return new RegionResponse(
                region.getRegionId(),
                region.getRegionCode(),
                region.getRegionName()
        );
    }
}