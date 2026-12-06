package com.bizsupportmatcher.backend.reference.internal.controller;

import com.bizsupportmatcher.backend.reference.internal.dto.RegionResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.SupportCategoryResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.TargetTypeResponse;
import com.bizsupportmatcher.backend.reference.internal.service.ReferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reference")
public class ReferenceController {

    private final ReferenceService referenceService;

    @GetMapping("/regions")
    public List<RegionResponse> getTopLevelRegions() {
        return referenceService.getTopLevelRegions();
    }

    @GetMapping("/regions/{parentId}/children")
    public List<RegionResponse> getChildRegions(
            @PathVariable("parentId") Short parentId
    ) {
        return referenceService.getChildRegions(parentId);
    }

    @GetMapping("/target-types")
    public List<TargetTypeResponse> getTargetTypes() {
        return referenceService.getTargetTypes();
    }

    @GetMapping("/support-categories")
    public List<SupportCategoryResponse> getSupportCategories() {
        return referenceService.getSupportCategories();
    }

}