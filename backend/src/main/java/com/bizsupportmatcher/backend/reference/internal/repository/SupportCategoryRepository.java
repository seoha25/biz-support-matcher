package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.SupportCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupportCategoryRepository extends JpaRepository<SupportCategory, Byte> {

    Optional<SupportCategory> findByCode(String code);

    List<SupportCategory> findAllByOrderBySortOrderAsc();

}
