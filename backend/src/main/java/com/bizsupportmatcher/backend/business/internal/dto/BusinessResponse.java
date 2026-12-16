package com.bizsupportmatcher.backend.business.internal.dto;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.Business;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record BusinessResponse(

        Long businessId,
        Short regionId,
        String businessName,
        BusinessFormCode businessFormCode,
        String industryCode,
        String industryName,
        LocalDate startDate,
        Integer employeeCount,
        AnnualRevenueBand annualRevenueBand,
        Set<Byte> supportCategoryIds,
        Set<Byte> targetTypeIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public static BusinessResponse from(
            Business business,
            Set<Byte> supportCategoryIds,
            Set<Byte> targetTypeIds
    ) {
        return new BusinessResponse(
                business.getBusinessId(),
                business.getRegionId(),
                business.getBusinessName(),
                business.getBusinessFormCode(),
                business.getIndustryCode(),
                business.getIndustryName(),
                business.getBusinessStartDate(),
                business.getEmployeeCount(),
                business.getAnnualRevenueBand(),
                Set.copyOf(supportCategoryIds),
                Set.copyOf(targetTypeIds),
                business.getCreatedAt(),
                business.getUpdatedAt()
        );
    }
}