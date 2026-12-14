package com.bizsupportmatcher.backend.business.internal.repository;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.Business;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessInterestCategory;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessInterestCategoryId;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("local")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class BusinessInterestCategoryRepositoryTest {

    @Autowired
    private BusinessInterestCategoryRepository
            businessInterestCategoryRepository;

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    private Long businessId;
    private Long secondBusinessId;

    private Byte firstCategoryId;
    private Byte secondCategoryId;

    @BeforeEach
    void setUp() {
        Short regionId = jdbcTemplate.queryForObject("""
                SELECT region_id
                FROM regions
                WHERE is_active = 1
                ORDER BY region_id
                LIMIT 1
                """,
                Short.class
        );

        Long firstUserId = createUser(
                "interest-test1@example.com"
        );

        Long secondUserId = createUser(
                "interest-test2@example.com"
        );

        businessId = createBusiness(
                firstUserId,
                regionId
        ).getBusinessId();

        secondBusinessId = createBusiness(
                secondUserId,
                regionId
        ).getBusinessId();

        List<Byte> categoryIds = jdbcTemplate.queryForList("""
                SELECT support_category_id
                FROM support_categories
                ORDER BY support_category_id
                LIMIT 2
                """,
                Byte.class
        );

        assertThat(categoryIds).hasSize(2);

        firstCategoryId = categoryIds.get(0);
        secondCategoryId = categoryIds.get(1);
    }

    private Long createUser(String email) {
        jdbcTemplate.update("""
                INSERT INTO users
                    (email, password, username, status,
                     created_at, updated_at)
                VALUES (?, ?, ?, ?,
                        CURRENT_TIMESTAMP(6),
                        CURRENT_TIMESTAMP(6))
                """,
                email,
                "testPassword",
                "테스트회원",
                "ACTIVE"
        );

        return jdbcTemplate.queryForObject("""
                SELECT user_id
                FROM users
                WHERE email = ?
                """,
                Long.class,
                email
        );
    }

    private Business createBusiness(
            Long userId,
            Short regionId
    ) {
        Business business = new Business(
                userId,
                regionId,
                "테스트 사업체",
                BusinessFormCode.INDIVIDUAL,
                "56111",
                "한식 음식점업",
                LocalDate.of(2020, 1, 1),
                5,
                AnnualRevenueBand.UNDER_100_MILLION
        );

        return businessRepository.saveAndFlush(business);
    }

    private BusinessInterestCategory createInterestCategory(
            Long businessId,
            Byte supportCategoryId
    ) {
        return new BusinessInterestCategory(
                businessId,
                supportCategoryId
        );
    }

    @Test
    void saveBusinessInterestCategory() {
        // given
        BusinessInterestCategory interestCategory =
                createInterestCategory(
                        businessId,
                        firstCategoryId
                );

        BusinessInterestCategoryId id =
                interestCategory.getId();

        // when
        businessInterestCategoryRepository
                .saveAndFlush(interestCategory);

        entityManager.clear();

        Optional<BusinessInterestCategory> result =
                businessInterestCategoryRepository.findById(id);

        // then
        assertThat(result).isPresent();

        assertThat(result.get().getId().getBusinessId())
                .isEqualTo(businessId);

        assertThat(result.get().getId().getSupportCategoryId())
                .isEqualTo(firstCategoryId);
    }

    @Test
    void findAllById_BusinessId() {
        // given
        BusinessInterestCategory firstCategory =
                createInterestCategory(
                        businessId,
                        firstCategoryId
                );

        BusinessInterestCategory secondCategory =
                createInterestCategory(
                        businessId,
                        secondCategoryId
                );

        BusinessInterestCategory otherBusinessCategory =
                createInterestCategory(
                        secondBusinessId,
                        firstCategoryId
                );

        businessInterestCategoryRepository.saveAll(
                List.of(
                        firstCategory,
                        secondCategory,
                        otherBusinessCategory
                )
        );

        businessInterestCategoryRepository.flush();

        entityManager.clear();

        // when
        List<BusinessInterestCategory> result =
                businessInterestCategoryRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).hasSize(2);

        assertThat(result)
                .allMatch(category ->
                        category.getId().getBusinessId()
                                .equals(businessId)
                );

        assertThat(result)
                .extracting(category ->
                        category.getId().getSupportCategoryId()
                )
                .containsExactlyInAnyOrder(
                        firstCategoryId,
                        secondCategoryId
                );
    }

    @Test
    void findAllById_BusinessIdWhenNotExists() {
        // when
        List<BusinessInterestCategory> result =
                businessInterestCategoryRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void saveSameCategoryForDifferentBusinesses() {
        // given
        BusinessInterestCategory firstCategory =
                createInterestCategory(
                        businessId,
                        firstCategoryId
                );

        BusinessInterestCategory secondCategory =
                createInterestCategory(
                        secondBusinessId,
                        firstCategoryId
                );

        // when
        businessInterestCategoryRepository.saveAll(
                List.of(firstCategory, secondCategory)
        );

        businessInterestCategoryRepository.flush();

        entityManager.clear();

        // then
        assertThat(
                businessInterestCategoryRepository
                        .existsById(firstCategory.getId())
        ).isTrue();

        assertThat(
                businessInterestCategoryRepository
                        .existsById(secondCategory.getId())
        ).isTrue();
    }

    @Test
    void saveDuplicateBusinessInterestCategory() {
        // given
        BusinessInterestCategory interestCategory =
                createInterestCategory(
                        businessId,
                        firstCategoryId
                );

        businessInterestCategoryRepository
                .saveAndFlush(interestCategory);

        // when & then
        assertThatThrownBy(() ->
                jdbcTemplate.update("""
                        INSERT INTO business_interest_categories
                            (business_id, support_category_id,
                             created_at)
                        VALUES (?, ?, CURRENT_TIMESTAMP(6))
                        """,
                        businessId,
                        firstCategoryId
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deleteBusinessInterestCategory() {
        // given
        BusinessInterestCategory firstCategory =
                createInterestCategory(
                        businessId,
                        firstCategoryId
                );

        BusinessInterestCategory secondCategory =
                createInterestCategory(
                        businessId,
                        secondCategoryId
                );

        businessInterestCategoryRepository.saveAll(
                List.of(firstCategory, secondCategory)
        );

        businessInterestCategoryRepository.flush();

        // when
        businessInterestCategoryRepository
                .deleteById(firstCategory.getId());

        businessInterestCategoryRepository.flush();

        entityManager.clear();

        List<BusinessInterestCategory> result =
                businessInterestCategoryRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).hasSize(1);

        assertThat(result.get(0).getId().getSupportCategoryId())
                .isEqualTo(secondCategoryId);

        assertThat(
                businessInterestCategoryRepository
                        .existsById(firstCategory.getId())
        ).isFalse();
    }
}