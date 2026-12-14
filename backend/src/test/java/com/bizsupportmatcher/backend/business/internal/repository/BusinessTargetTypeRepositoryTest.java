package com.bizsupportmatcher.backend.business.internal.repository;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.Business;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessTargetType;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessTargetTypeId;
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
class BusinessTargetTypeRepositoryTest {

    @Autowired
    private BusinessTargetTypeRepository
            businessTargetTypeRepository;

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    private Long businessId;
    private Long secondBusinessId;

    private Byte firstTargetTypeId;
    private Byte secondTargetTypeId;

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
                "target-test1@example.com"
        );

        Long secondUserId = createUser(
                "target-test2@example.com"
        );

        businessId = createBusiness(
                firstUserId,
                regionId
        ).getBusinessId();

        secondBusinessId = createBusiness(
                secondUserId,
                regionId
        ).getBusinessId();

        List<Byte> targetTypeIds = jdbcTemplate.queryForList("""
                SELECT target_type_id
                FROM target_types
                ORDER BY target_type_id
                LIMIT 2
                """,
                Byte.class
        );

        assertThat(targetTypeIds).hasSize(2);

        firstTargetTypeId = targetTypeIds.get(0);
        secondTargetTypeId = targetTypeIds.get(1);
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

    private BusinessTargetType createTargetType(
            Long businessId,
            Byte targetTypeId
    ) {
        return new BusinessTargetType(
                businessId,
                targetTypeId
        );
    }

    @Test
    void saveBusinessTargetType() {
        // given
        BusinessTargetType targetType =
                createTargetType(
                        businessId,
                        firstTargetTypeId
                );

        BusinessTargetTypeId id = targetType.getId();

        // when
        businessTargetTypeRepository.saveAndFlush(targetType);

        entityManager.clear();

        Optional<BusinessTargetType> result =
                businessTargetTypeRepository.findById(id);

        // then
        assertThat(result).isPresent();

        assertThat(result.get().getId().getBusinessId())
                .isEqualTo(businessId);

        assertThat(result.get().getId().getTargetTypeId())
                .isEqualTo(firstTargetTypeId);
    }

    @Test
    void findAllById_BusinessId() {
        // given
        BusinessTargetType firstTargetType =
                createTargetType(
                        businessId,
                        firstTargetTypeId
                );

        BusinessTargetType secondTargetType =
                createTargetType(
                        businessId,
                        secondTargetTypeId
                );

        BusinessTargetType otherBusinessTargetType =
                createTargetType(
                        secondBusinessId,
                        firstTargetTypeId
                );

        businessTargetTypeRepository.saveAll(
                List.of(
                        firstTargetType,
                        secondTargetType,
                        otherBusinessTargetType
                )
        );

        businessTargetTypeRepository.flush();

        entityManager.clear();

        // when
        List<BusinessTargetType> result =
                businessTargetTypeRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).hasSize(2);

        assertThat(result)
                .allMatch(targetType ->
                        targetType.getId().getBusinessId()
                                .equals(businessId)
                );

        assertThat(result)
                .extracting(targetType ->
                        targetType.getId().getTargetTypeId()
                )
                .containsExactlyInAnyOrder(
                        firstTargetTypeId,
                        secondTargetTypeId
                );
    }

    @Test
    void findAllById_BusinessIdWhenNotExists() {
        // when
        List<BusinessTargetType> result =
                businessTargetTypeRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void saveSameTargetTypeForDifferentBusinesses() {
        // given
        BusinessTargetType firstTargetType =
                createTargetType(
                        businessId,
                        firstTargetTypeId
                );

        BusinessTargetType secondTargetType =
                createTargetType(
                        secondBusinessId,
                        firstTargetTypeId
                );

        // when
        businessTargetTypeRepository.saveAll(
                List.of(firstTargetType, secondTargetType)
        );

        businessTargetTypeRepository.flush();

        entityManager.clear();

        // then
        assertThat(
                businessTargetTypeRepository
                        .existsById(firstTargetType.getId())
        ).isTrue();

        assertThat(
                businessTargetTypeRepository
                        .existsById(secondTargetType.getId())
        ).isTrue();
    }

    @Test
    void saveDuplicateBusinessTargetType() {
        // given
        BusinessTargetType targetType =
                createTargetType(
                        businessId,
                        firstTargetTypeId
                );

        businessTargetTypeRepository.saveAndFlush(targetType);

        // when & then
        assertThatThrownBy(() ->
                jdbcTemplate.update("""
                        INSERT INTO business_target_types
                            (business_id, target_type_id,
                             created_at)
                        VALUES (?, ?, CURRENT_TIMESTAMP(6))
                        """,
                        businessId,
                        firstTargetTypeId
                )
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deleteBusinessTargetType() {
        // given
        BusinessTargetType firstTargetType =
                createTargetType(
                        businessId,
                        firstTargetTypeId
                );

        BusinessTargetType secondTargetType =
                createTargetType(
                        businessId,
                        secondTargetTypeId
                );

        businessTargetTypeRepository.saveAll(
                List.of(firstTargetType, secondTargetType)
        );

        businessTargetTypeRepository.flush();

        // when
        businessTargetTypeRepository
                .deleteById(firstTargetType.getId());

        businessTargetTypeRepository.flush();

        entityManager.clear();

        List<BusinessTargetType> result =
                businessTargetTypeRepository
                        .findAllById_BusinessId(businessId);

        // then
        assertThat(result).hasSize(1);

        assertThat(result.get(0).getId().getTargetTypeId())
                .isEqualTo(secondTargetTypeId);

        assertThat(
                businessTargetTypeRepository
                        .existsById(firstTargetType.getId())
        ).isFalse();
    }
}