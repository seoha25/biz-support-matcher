package com.bizsupportmatcher.backend.business.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "businesses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "business_id")
    private Long businessId;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "region_id", nullable = false)
    private Short regionId;

    @Column(name = "business_name", nullable = false, length = 200)
    private String businessName;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_form_code", nullable = false, length = 30)
    private BusinessFormCode businessFormCode;

    @Column(name = "industry_code", nullable = false, length = 20)
    private String industryCode;

    @Column(name = "industry_name", nullable = false, length = 100)
    private String industryName;

    @Column(name = "business_start_date", nullable = false)
    private LocalDate businessStartDate;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "annual_revenue_band", length = 30)
    private AnnualRevenueBand annualRevenueBand;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Business(
            Long userId,
            Short regionId,
            String businessName,
            BusinessFormCode businessFormCode,
            String industryCode,
            String industryName,
            LocalDate businessStartDate,
            Integer employeeCount,
            AnnualRevenueBand annualRevenueBand
    ) {
        this.userId = userId;
        this.regionId = regionId;
        this.businessName = businessName;
        this.businessFormCode = businessFormCode;
        this.industryCode = industryCode;
        this.industryName = industryName;
        this.businessStartDate = businessStartDate;
        this.employeeCount = employeeCount;
        this.annualRevenueBand = annualRevenueBand;
    }

    public void update(
            Short regionId,
            String businessName,
            BusinessFormCode businessFormCode,
            String industryCode,
            String industryName,
            LocalDate businessStartDate,
            Integer employeeCount,
            AnnualRevenueBand annualRevenueBand
    ) {
        this.regionId = regionId;
        this.businessName = businessName;
        this.businessFormCode = businessFormCode;
        this.industryCode = industryCode;
        this.industryName = industryName;
        this.businessStartDate = businessStartDate;
        this.employeeCount = employeeCount;
        this.annualRevenueBand = annualRevenueBand;
    }

    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}