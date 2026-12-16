package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.SupportCategory;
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
class SupportCategoryRepositoryTest {

    @Autowired
    private SupportCategoryRepository supportCategoryRepository;

    @Test
    void findAllTest() {
        List<SupportCategory> supportCategories =
                supportCategoryRepository.findAll();

        assertThat(supportCategories).isNotEmpty();
    }

    @Test
    void findByCode() {
        String code = "MANAGEMENT";

        Optional<SupportCategory> result =
                supportCategoryRepository.findByCode(code);

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo(code);
    }

    @Test
    void findAllByOrderBySortOrderAsc() {
        List<SupportCategory> supportCategories =
                supportCategoryRepository
                        .findAllByOrderBySortOrderAsc();

        assertThat(supportCategories).isNotEmpty();

        assertThat(supportCategories)
                .extracting(SupportCategory::getSortOrder)
                .isSorted();
    }

    // 신규: 모든 ID가 존재하는 경우
    @Test
    void countBySupportCategoryIdInReturnsCountForExistingIds() {
        Set<Byte> supportCategoryIds =
                supportCategoryRepository.findAll().stream()
                        .limit(2)
                        .map(SupportCategory::getSupportCategoryId)
                        .collect(Collectors.toSet());

        assertThat(supportCategoryIds).hasSize(2);

        long result = supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds);

        assertThat(result).isEqualTo(2L);
    }

    // 신규: 일부 ID만 존재하는 경우
    @Test
    void countBySupportCategoryIdInReturnsCountForPartiallyExistingIds() {
        Byte existingId = supportCategoryRepository.findAll()
                .getFirst()
                .getSupportCategoryId();

        Byte missingId = -1;

        assertThat(supportCategoryRepository.existsById(missingId))
                .isFalse();

        Set<Byte> supportCategoryIds =
                Set.of(existingId, missingId);

        long result = supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds);

        assertThat(result).isEqualTo(1L);
    }

    // 신규: 모든 ID가 존재하지 않는 경우
    @Test
    void countBySupportCategoryIdInReturnsZeroForMissingIds() {
        Byte firstMissingId = -1;
        Byte secondMissingId = -2;

        assertThat(supportCategoryRepository.existsById(firstMissingId))
                .isFalse();

        assertThat(supportCategoryRepository.existsById(secondMissingId))
                .isFalse();

        Set<Byte> supportCategoryIds =
                Set.of(firstMissingId, secondMissingId);

        long result = supportCategoryRepository
                .countBySupportCategoryIdIn(supportCategoryIds);

        assertThat(result).isZero();
    }
}