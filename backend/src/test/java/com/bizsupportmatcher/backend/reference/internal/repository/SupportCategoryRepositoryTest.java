package com.bizsupportmatcher.backend.reference.internal.repository;

import com.bizsupportmatcher.backend.reference.internal.domain.SupportCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional(readOnly = true)
class SupportCategoryRepositoryTest {

    @Autowired
    private SupportCategoryRepository supportCategoryRepository;

    @Test
    void findAll() {
        List<SupportCategory> supportCategories =
                supportCategoryRepository.findAll();

        assertThat(supportCategories).isNotEmpty();
        assertThat(supportCategories).hasSize(8);
    }

    @Test
    void findByCode() {
        String code = "MANAGEMENT";

        Optional<SupportCategory> result =
                supportCategoryRepository.findByCode(code);

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo(code);
        assertThat(result.get().getName()).isEqualTo("경영");
    }

    @Test
    void findAllByOrderBySortOrderAsc() {
        List<SupportCategory> supportCategories =
                supportCategoryRepository.findAllByOrderBySortOrderAsc();

        assertThat(supportCategories).isNotEmpty();

        assertThat(supportCategories)
                .extracting(SupportCategory::getSortOrder)
                .isSorted();
    }
}