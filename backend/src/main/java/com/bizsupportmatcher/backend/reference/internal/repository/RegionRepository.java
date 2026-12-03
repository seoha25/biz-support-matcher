package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.Region;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegionRepository extends JpaRepository<Region, Short> {

    Optional<Region> findByRegionCode(String regionCode);

    List<Region> findAllByIsActiveTrue();

    List<Region> findAllByParentIsNullAndIsActiveTrue();

    List<Region> findAllByParent_RegionIdAndIsActiveTrue(Short parentId);
}
