package com.bizsupportmatcher.backend.reference.internal.service;

import com.bizsupportmatcher.backend.reference.ReferenceApi;
import com.bizsupportmatcher.backend.reference.internal.repository.RegionRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.SupportCategoryRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.TargetTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceApiImpl implements ReferenceApi {

    private final RegionRepository regionRepository;
    private final SupportCategoryRepository supportCategoryRepository;
    private final TargetTypeRepository targetTypeRepository;

    @Override
    public boolean existsActiveRegion(Short regionId) {
        return regionRepository
                .existsByRegionIdAndIsActiveTrue(regionId);
    }

    @Override
    public boolean existsAllSupportCategories(
            Set<Byte> supportCategoryIds
    ) {
        if (supportCategoryIds.isEmpty()) {
            return true;
        }

        return supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds)
                == supportCategoryIds.size();
    }

    @Override
    public boolean existsAllTargetTypes(
            Set<Byte> targetTypeIds
    ) {
        if (targetTypeIds.isEmpty()) {
            return true;
        }

        return targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds)
                == targetTypeIds.size();
    }
}