package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.Region;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional(readOnly = true)
class RegionRepositoryTest {

    @Autowired
    private RegionRepository regionRepository;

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
}