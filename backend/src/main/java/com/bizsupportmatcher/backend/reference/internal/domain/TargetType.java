package com.bizsupportmatcher.backend.reference.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "target_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TargetType {

    @Id
    @Column(name = "target_type_id", nullable = false)
    private Byte targetTypeId;

    @Column(name = "code", nullable = false,
            unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Byte sortOrder;

    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
