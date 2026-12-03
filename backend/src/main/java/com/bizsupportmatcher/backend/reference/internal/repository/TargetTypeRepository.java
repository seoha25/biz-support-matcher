package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TargetTypeRepository extends JpaRepository<TargetType, Byte> {

    Optional<TargetType> findByCode(String code);

    List<TargetType> findAllByOrderBySortOrderAsc();
}
