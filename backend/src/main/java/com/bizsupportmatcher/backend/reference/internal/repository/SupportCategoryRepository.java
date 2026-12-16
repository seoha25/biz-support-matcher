package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.SupportCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SupportCategoryRepository
        extends JpaRepository<SupportCategory, Byte> {

    List<SupportCategory> findAllByOrderBySortOrderAsc();

    Optional<SupportCategory> findByCode(String code);

    long countBySupportCategoryIdIn(Set<Byte> supportCategoryIds);
}