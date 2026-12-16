package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.Region;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegionRepository extends JpaRepository<Region, Short> {

    List<Region> findAllByParentIsNullAndIsActiveTrue();

    List<Region> findAllByParent_RegionIdAndIsActiveTrue(
            Short parentId
    );

    List<Region> findAllByIsActiveTrue();

    Optional<Region> findByRegionCode(String regionCode);

    boolean existsByRegionIdAndIsActiveTrue(Short regionId);
}