package com.bizsupportmatcher.backend.business.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "business_interest_categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessInterestCategory {

    @EmbeddedId
    private BusinessInterestCategoryId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BusinessInterestCategory(Long businessId, Byte supportCategoryId) {
        this.id = new BusinessInterestCategoryId(businessId, supportCategoryId);
    }

    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}