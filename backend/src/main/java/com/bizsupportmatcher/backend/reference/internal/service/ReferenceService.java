package com.bizsupportmatcher.backend.reference.internal.service;

import com.bizsupportmatcher.backend.reference.internal.dto.RegionResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.SupportCategoryResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.TargetTypeResponse;
import com.bizsupportmatcher.backend.reference.internal.repository.RegionRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.TargetTypeRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.SupportCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceService {

    private final RegionRepository regionRepository;
    private final TargetTypeRepository targetTypeRepository;
    private final SupportCategoryRepository supportCategoryRepository;

    public List<RegionResponse> getTopLevelRegions() {
        return regionRepository
                .findAllByParentIsNullAndIsActiveTrue()
                .stream()
                .map(RegionResponse::from)
                .toList();
    }

    public List<RegionResponse> getChildRegions(Short parentId) {
        return regionRepository
                .findAllByParent_RegionIdAndIsActiveTrue(parentId)
                .stream()
                .map(RegionResponse::from)
                .toList();
    }

    public List<TargetTypeResponse> getTargetTypes() {
        return targetTypeRepository
                .findAllByOrderBySortOrderAsc()
                .stream()
                .map(TargetTypeResponse::from)
                .toList();
    }

    public List<SupportCategoryResponse> getSupportCategories() {
        return supportCategoryRepository
                .findAllByOrderBySortOrderAsc()
                .stream()
                .map(SupportCategoryResponse::from)
                .toList();
    }

}