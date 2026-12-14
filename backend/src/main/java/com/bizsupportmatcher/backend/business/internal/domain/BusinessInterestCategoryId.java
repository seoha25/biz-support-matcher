package com.bizsupportmatcher.backend.business.internal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode
public class BusinessInterestCategoryId implements Serializable {

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "support_category_id", nullable = false)
    private Byte supportCategoryId;
}