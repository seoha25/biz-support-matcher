package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.TargetType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional(readOnly = true)
class TargetTypeRepositoryTest {

    @Autowired
    private TargetTypeRepository targetTypeRepository;

    @Test
    void findAll() {
        List<TargetType> targetTypes = targetTypeRepository.findAll();

        assertThat(targetTypes).isNotEmpty();
        assertThat(targetTypes).hasSize(8);
    }

    @Test
    void findByCode() {
        String code = "SMALL_BUSINESS";

        Optional<TargetType> result = targetTypeRepository.findByCode(code);

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo(code);
        assertThat(result.get().getName()).isEqualTo("소상공인");
    }

    @Test
    void findAllByOrderBySortOrderAsc() {
        List<TargetType> targetTypes =
                targetTypeRepository.findAllByOrderBySortOrderAsc();

        assertThat(targetTypes).isNotEmpty();

        assertThat(targetTypes)
                .extracting(TargetType::getSortOrder)
                .isSorted();
    }

    // 신규: 모든 ID가 존재하는 경우
    @Test
    void countByTargetTypeIdInReturnsCountForExistingIds() {
        Set<Byte> targetTypeIds =
                targetTypeRepository.findAll().stream()
                        .limit(2)
                        .map(TargetType::getTargetTypeId)
                        .collect(Collectors.toSet());

        assertThat(targetTypeIds).hasSize(2);

        long result = targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds);

        assertThat(result).isEqualTo(2L);
    }

    // 신규: 일부 ID만 존재하는 경우
    @Test
    void countByTargetTypeIdInReturnsCountForPartiallyExistingIds() {
        Byte existingId = targetTypeRepository.findAll()
                .getFirst()
                .getTargetTypeId();

        Byte missingId = -1;

        assertThat(targetTypeRepository.existsById(missingId))
                .isFalse();

        Set<Byte> targetTypeIds =
                Set.of(existingId, missingId);

        long result = targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds);

        assertThat(result).isEqualTo(1L);
    }

    // 신규: 모든 ID가 존재하지 않는 경우
    @Test
    void countByTargetTypeIdInReturnsZeroForMissingIds() {
        Byte firstMissingId = -1;
        Byte secondMissingId = -2;

        assertThat(targetTypeRepository.existsById(firstMissingId))
                .isFalse();

        assertThat(targetTypeRepository.existsById(secondMissingId))
                .isFalse();

        Set<Byte> targetTypeIds =
                Set.of(firstMissingId, secondMissingId);

        long result = targetTypeRepository
                .countByTargetTypeIdIn(targetTypeIds);

        assertThat(result).isZero();
    }
}