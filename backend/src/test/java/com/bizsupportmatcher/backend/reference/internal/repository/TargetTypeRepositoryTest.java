package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.TargetType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
}