package com.bizsupportmatcher.backend.reference.internal.service;

import com.bizsupportmatcher.backend.reference.internal.repository.RegionRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.SupportCategoryRepository;
import com.bizsupportmatcher.backend.reference.internal.repository.TargetTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReferenceApiImplTest {

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private SupportCategoryRepository supportCategoryRepository;

    @Mock
    private TargetTypeRepository targetTypeRepository;

    @InjectMocks
    private ReferenceApiImpl referenceApi;

    @Test
    void existsActiveRegionReturnsTrueForActiveRegion() {
        Short regionId = 1;

        when(regionRepository
                .existsByRegionIdAndIsActiveTrue(regionId))
                .thenReturn(true);

        boolean result = referenceApi.existsActiveRegion(regionId);

        assertThat(result).isTrue();

        verify(regionRepository)
                .existsByRegionIdAndIsActiveTrue(regionId);
    }

    @Test
    void existsActiveRegionReturnsFalseForInvalidRegion() {
        Short regionId = -1;

        when(regionRepository
                .existsByRegionIdAndIsActiveTrue(regionId))
                .thenReturn(false);

        boolean result = referenceApi.existsActiveRegion(regionId);

        assertThat(result).isFalse();

        verify(regionRepository)
                .existsByRegionIdAndIsActiveTrue(regionId);
    }

    @Test
    void existsAllSupportCategoriesReturnsTrueForExistingIds() {
        Set<Byte> supportCategoryIds =
                Set.of((byte) 1, (byte) 2);

        when(supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds))
                .thenReturn(2L);

        boolean result = referenceApi
                .existsAllSupportCategories(supportCategoryIds);

        assertThat(result).isTrue();

        verify(supportCategoryRepository)
                .countBySupportCategoryIdIn(supportCategoryIds);
    }

    @Test
    void existsAllSupportCategoriesReturnsFalseForMissingIds() {
        Set<Byte> supportCategoryIds =
                Set.of((byte) 1, (byte) -1);

        when(supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds))
                .thenReturn(1L);

        boolean result = referenceApi
                .existsAllSupportCategories(supportCategoryIds);

        assertThat(result).isFalse();

        verify(supportCategoryRepository)
                .countBySupportCategoryIdIn(supportCategoryIds);
    }

    @Test
    void existsAllSupportCategoriesReturnsTrueForEmptySet() {
        Set<Byte> supportCategoryIds = Set.of();

        boolean result = referenceApi
                .existsAllSupportCategories(supportCategoryIds);

        assertThat(result).isTrue();

        verifyNoInteractions(supportCategoryRepository);
    }

    @Test
    void existsAllTargetTypesReturnsTrueForExistingIds() {
        Set<Byte> targetTypeIds =
                Set.of((byte) 1, (byte) 2);

        when(targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds))
                .thenReturn(2L);

        boolean result = referenceApi
                .existsAllTargetTypes(targetTypeIds);

        assertThat(result).isTrue();

        verify(targetTypeRepository)
                .countByTargetTypeIdIn(targetTypeIds);
    }

    @Test
    void existsAllTargetTypesReturnsFalseForMissingIds() {
        Set<Byte> targetTypeIds =
                Set.of((byte) 1, (byte) -1);

        when(targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds))
                .thenReturn(1L);

        boolean result = referenceApi
                .existsAllTargetTypes(targetTypeIds);

        assertThat(result).isFalse();

        verify(targetTypeRepository)
                .countByTargetTypeIdIn(targetTypeIds);
    }

    @Test
    void existsAllTargetTypesReturnsTrueForEmptySet() {
        Set<Byte> targetTypeIds = Set.of();

        boolean result = referenceApi
                .existsAllTargetTypes(targetTypeIds);

        assertThat(result).isTrue();

        verifyNoInteractions(targetTypeRepository);
    }
}