package com.bizsupportmatcher.backend.reference.internal.service;

import com.bizsupportmatcher.backend.reference.internal.dto.RegionResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.SupportCategoryResponse;
import com.bizsupportmatcher.backend.reference.internal.dto.TargetTypeResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional(readOnly = true)
class ReferenceServiceTest {

    @Autowired
    private ReferenceService referenceService;

    @Test
    void getTopLevelRegions() {
        List<RegionResponse> regions =
                referenceService.getTopLevelRegions();

        assertThat(regions).isNotEmpty();

        assertThat(regions).anySatisfy(region -> {
            assertThat(region.regionId()).isNotNull();
            assertThat(region.regionCode()).isEqualTo("1100000000");
            assertThat(region.regionName()).isEqualTo("서울특별시");
        });
    }

    @Test
    void getChildRegions() {
        RegionResponse parent = referenceService.getTopLevelRegions()
                .stream()
                .filter(region -> region.regionCode().equals("1100000000"))
                .findFirst()
                .orElseThrow();

        List<RegionResponse> regions =
                referenceService.getChildRegions(parent.regionId());

        assertThat(regions).isNotEmpty();

        assertThat(regions).anySatisfy(region -> {
            assertThat(region.regionId()).isNotNull();
            assertThat(region.regionCode()).isEqualTo("1111000000");
            assertThat(region.regionName()).isEqualTo("종로구");
        });
    }

    @Test
    void getTargetTypes() {
        List<TargetTypeResponse> targetTypes =
                referenceService.getTargetTypes();

        assertThat(targetTypes).hasSize(8);

        assertThat(targetTypes).anySatisfy(targetType -> {
            assertThat(targetType.targetTypeId()).isEqualTo((byte) 1);
            assertThat(targetType.code()).isEqualTo("SMALL_BUSINESS");
            assertThat(targetType.name()).isEqualTo("소상공인");
        });

        assertThat(targetTypes)
                .extracting(TargetTypeResponse::code)
                .containsExactly(
                        "SMALL_BUSINESS",
                        "SME",
                        "STARTUP_VENTURE",
                        "SOCIAL_ENTERPRISE",
                        "WOMEN_ENTERPRISE",
                        "VILLAGE_ENTERPRISE",
                        "DISABLED_ENTERPRISE",
                        "OTHER"
                );
    }

    @Test
    void getSupportCategories() {
        List<SupportCategoryResponse> supportCategories =
                referenceService.getSupportCategories();

        assertThat(supportCategories).hasSize(8);

        assertThat(supportCategories).anySatisfy(category -> {
            assertThat(category.supportCategoryId()).isEqualTo((byte) 1);
            assertThat(category.code()).isEqualTo("MANAGEMENT");
            assertThat(category.name()).isEqualTo("경영");
        });

        assertThat(supportCategories)
                .extracting(SupportCategoryResponse::code)
                .containsExactly(
                        "MANAGEMENT",
                        "TECHNOLOGY",
                        "FINANCE",
                        "STARTUP",
                        "EXPORT",
                        "DOMESTIC",
                        "HUMAN_RESOURCES",
                        "OTHER"
                );
    }
}