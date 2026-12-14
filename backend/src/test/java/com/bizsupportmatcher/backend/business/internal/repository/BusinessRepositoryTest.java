package com.bizsupportmatcher.backend.business.internal.repository;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.Business;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("local")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class BusinessRepositoryTest {

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    private Long userId;
    private Short regionId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("""
                INSERT INTO users (email, password, username, status)
                VALUES (?, ?, ?, ?)
                """,
                "business-test@example.com",
                "testPassword",
                "테스트회원",
                "ACTIVE"
        );

        userId = jdbcTemplate.queryForObject("""
                SELECT user_id
                FROM users
                WHERE email = ?
                """,
                Long.class,
                "business-test@example.com"
        );

        regionId = jdbcTemplate.queryForObject("""
                SELECT region_id
                FROM regions
                WHERE is_active = 1
                ORDER BY region_id
                LIMIT 1
                """,
                Short.class
        );
    }

    private Business createBusiness(Long userId, Short regionId) {
        return new Business(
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
    }

    @Test
    void saveBusiness() {
        // given
        Business business = createBusiness(userId, regionId);

        // when
        Business savedBusiness = businessRepository.saveAndFlush(business);

        // then
        assertThat(savedBusiness.getBusinessId()).isNotNull();
        assertThat(savedBusiness.getUserId()).isEqualTo(userId);
        assertThat(savedBusiness.getRegionId()).isEqualTo(regionId);
        assertThat(savedBusiness.getBusinessName()).isEqualTo("테스트 사업체");
    }

    @Test
    void findByUserId() {
        // given
        Business business = createBusiness(userId, regionId);
        businessRepository.saveAndFlush(business);

        entityManager.clear();

        // when
        Optional<Business> result = businessRepository.findByUserId(userId);

        // then
        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo(userId);
        assertThat(result.get().getBusinessName()).isEqualTo("테스트 사업체");
    }

    @Test
    void findByUserIdWhenNotExists() {
        // when
        Optional<Business> result = businessRepository.findByUserId(userId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void existsByUserId() {
        // given
        Business business = createBusiness(userId, regionId);
        businessRepository.saveAndFlush(business);

        // when
        boolean result = businessRepository.existsByUserId(userId);

        // then
        assertThat(result).isTrue();
    }

    @Test
    void existsByUserIdWhenNotExists() {
        // when
        boolean result = businessRepository.existsByUserId(userId);

        // then
        assertThat(result).isFalse();
    }

    @Test
    void saveDuplicateBusiness() {
        // given
        Business firstBusiness = createBusiness(userId, regionId);
        businessRepository.saveAndFlush(firstBusiness);

        Business secondBusiness = createBusiness(userId, regionId);

        // when & then
        assertThatThrownBy(() ->
                businessRepository.saveAndFlush(secondBusiness)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}