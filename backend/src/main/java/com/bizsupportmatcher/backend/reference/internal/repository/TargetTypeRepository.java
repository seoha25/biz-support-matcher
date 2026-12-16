package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TargetTypeRepository
        extends JpaRepository<TargetType, Byte> {

    List<TargetType> findAllByOrderBySortOrderAsc();

    Optional<TargetType> findByCode(String code);

    long countByTargetTypeIdIn(Set<Byte> targetTypeIds);
}