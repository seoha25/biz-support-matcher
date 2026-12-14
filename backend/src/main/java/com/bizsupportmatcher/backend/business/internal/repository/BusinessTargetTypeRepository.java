package com.bizsupportmatcher.backend.business.internal.repository;

import com.bizsupportmatcher.backend.business.internal.domain.BusinessTargetType;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessTargetTypeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessTargetTypeRepository
        extends JpaRepository<BusinessTargetType, BusinessTargetTypeId> {

    List<BusinessTargetType> findAllById_BusinessId(Long businessId);
}