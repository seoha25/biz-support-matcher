package com.bizsupportmatcher.backend.business.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "business_target_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessTargetType {

    @EmbeddedId
    private BusinessTargetTypeId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BusinessTargetType(Long businessId, Byte targetTypeId) {
        this.id = new BusinessTargetTypeId(businessId, targetTypeId);
    }

    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}