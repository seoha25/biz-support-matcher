package com.bizsupportmatcher.backend.business.internal.dto;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.Set;

public record BusinessCreateRequest(

        @NotNull
        Short regionId,

        @NotBlank
        String businessName,

        @NotNull
        BusinessFormCode businessFormCode,

        @NotBlank
        String industryCode,

        @NotBlank
        String industryName,

        @NotNull
        @PastOrPresent
        LocalDate businessStartDate,

        @NotNull
        @PositiveOrZero
        Integer employeeCount,

        @NotNull
        AnnualRevenueBand annualRevenueBand,

        @NotNull
        Set<@NotNull Byte> supportCategoryIds,

        @NotNull
        Set<@NotNull Byte> targetTypeIds

) {
}