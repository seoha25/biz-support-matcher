package com.bizsupportmatcher.backend.business.internal.repository;

import com.bizsupportmatcher.backend.business.internal.domain.BusinessInterestCategory;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessInterestCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessInterestCategoryRepository
        extends JpaRepository<BusinessInterestCategory, BusinessInterestCategoryId> {

    List<BusinessInterestCategory> findAllById_BusinessId(Long businessId);
}