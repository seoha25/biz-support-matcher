package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.Region;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional(readOnly = true)
class RegionRepositoryTest {

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void findAllTest() {
        List<Region> regions = regionRepository.findAll();

        assertThat(regions).isNotEmpty();
    }

    @Test
    void findByRegionCode() {
        String regionCode = "1100000000";

        Optional<Region> result = regionRepository.findByRegionCode(regionCode);

        assertThat(result).isPresent();
        assertThat(result.get().getRegionCode()).isEqualTo(regionCode);
    }

    @Test
    void findAllByIsActiveTrue() {
        List<Region> regions = regionRepository.findAllByIsActiveTrue();

        assertThat(regions).isNotEmpty();
        assertThat(regions).allMatch(Region::getIsActive);
    }

    @Test
    void findAllByParentIsNullAndIsActiveTrue() {
        List<Region> regions =
                regionRepository.findAllByParentIsNullAndIsActiveTrue();

        assertThat(regions).isNotEmpty();
        assertThat(regions).allMatch(region -> region.getParent() == null);
        assertThat(regions).allMatch(Region::getIsActive);
    }

    @Test
    void findAllByParent_RegionIdAndIsActiveTrue() {
        Region parent = regionRepository.findByRegionCode("1100000000")
                .orElseThrow();

        List<Region> regions =
                regionRepository.findAllByParent_RegionIdAndIsActiveTrue(
                        parent.getRegionId());

        assertThat(regions).isNotEmpty();
        assertThat(regions).allMatch(region ->
                region.getParent().getRegionId().equals(parent.getRegionId()));
        assertThat(regions).allMatch(Region::getIsActive);
    }

    // 신규: 활성화된 지역 검증
    @Test
    void existsByRegionIdAndIsActiveTrueReturnsTrueForActiveRegion() {
        Region region = regionRepository.findAllByIsActiveTrue()
                .getFirst();

        boolean result = regionRepository
                .existsByRegionIdAndIsActiveTrue(region.getRegionId());

        assertThat(result).isTrue();
    }

    // 신규: 존재하지 않는 지역 검증
    @Test
    void existsByRegionIdAndIsActiveTrueReturnsFalseForMissingRegion() {
        Short regionId = -1;

        assertThat(regionRepository.existsById(regionId)).isFalse();

        boolean result = regionRepository
                .existsByRegionIdAndIsActiveTrue(regionId);

        assertThat(result).isFalse();
    }

    // 신규: 비활성화된 지역 검증
    @Test
    @Transactional
    void existsByRegionIdAndIsActiveTrueReturnsFalseForInactiveRegion() {
        Region region = regionRepository.findAllByIsActiveTrue()
                .getFirst();

        Short regionId = region.getRegionId();

        int updatedRows = jdbcTemplate.update(
                "UPDATE regions SET is_active = 0 WHERE region_id = ?",
                regionId
        );

        assertThat(updatedRows).isEqualTo(1);

        boolean result = regionRepository
                .existsByRegionIdAndIsActiveTrue(regionId);

        assertThat(result).isFalse();
    }
}