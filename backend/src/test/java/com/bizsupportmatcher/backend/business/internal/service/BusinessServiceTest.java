package com.bizsupportmatcher.backend.business.internal.service;

import com.bizsupportmatcher.backend.business.internal.domain.AnnualRevenueBand;
import com.bizsupportmatcher.backend.business.internal.domain.Business;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessFormCode;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessInterestCategory;
import com.bizsupportmatcher.backend.business.internal.domain.BusinessTargetType;
import com.bizsupportmatcher.backend.business.internal.dto.BusinessCreateRequest;
import com.bizsupportmatcher.backend.business.internal.dto.BusinessUpdateRequest;
import com.bizsupportmatcher.backend.business.internal.dto.BusinessResponse;
import com.bizsupportmatcher.backend.business.internal.repository.BusinessRepository;
import com.bizsupportmatcher.backend.business.internal.repository.BusinessInterestCategoryRepository;
import com.bizsupportmatcher.backend.business.internal.repository.BusinessTargetTypeRepository;
import com.bizsupportmatcher.backend.global.exception.BusinessException;
import com.bizsupportmatcher.backend.global.exception.ErrorCode;
import com.bizsupportmatcher.backend.reference.ReferenceApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    @Mock
    private BusinessRepository businessRepository;

    @Mock
    private BusinessInterestCategoryRepository
            businessInterestCategoryRepository;

    @Mock
    private BusinessTargetTypeRepository
            businessTargetTypeRepository;

    @Mock
    private ReferenceApi referenceApi;

    @InjectMocks
    private BusinessService businessService;

    @Captor
    private ArgumentCaptor<Iterable<BusinessInterestCategory>>
            interestCategoryCaptor;

    @Captor
    private ArgumentCaptor<Iterable<BusinessTargetType>>
            targetTypeCaptor;

    // 사업체 정상 등록
    @Test
    void createBusinessSuccess() {
        Long userId = 1L;

        BusinessCreateRequest request = createRequest();

        when(businessRepository.existsByUserId(userId))
                .thenReturn(false);

        mockValidReferences(
                request.regionId(),
                request.supportCategoryIds(),
                request.targetTypeIds()
        );

        when(businessRepository.save(any(Business.class)))
                .thenAnswer(invocation -> {
                    Business business = invocation.getArgument(0);

                    ReflectionTestUtils.setField(
                            business,
                            "businessId",
                            100L
                    );

                    return business;
                });

        BusinessResponse response =
                businessService.createBusiness(userId, request);

        assertThat(response.businessId()).isEqualTo(100L);
        assertThat(response.businessName()).isEqualTo("테스트 사업체");
        assertThat(response.supportCategoryIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);
        assertThat(response.targetTypeIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        verify(businessRepository)
                .existsByUserId(userId);

        verify(businessRepository)
                .save(any(Business.class));

        verify(businessInterestCategoryRepository)
                .saveAll(interestCategoryCaptor.capture());

        assertThat(interestCategoryCaptor.getValue())
                .extracting(category ->
                        category.getId().getSupportCategoryId())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        assertThat(interestCategoryCaptor.getValue())
                .allMatch(category ->
                        category.getId().getBusinessId().equals(100L));

        verify(businessTargetTypeRepository)
                .saveAll(targetTypeCaptor.capture());

        assertThat(targetTypeCaptor.getValue())
                .extracting(targetType ->
                        targetType.getId().getTargetTypeId())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        assertThat(targetTypeCaptor.getValue())
                .allMatch(targetType ->
                        targetType.getId().getBusinessId().equals(100L));
    }

    // 사업체 중복 등록
    @Test
    void createBusinessThrowsExceptionWhenAlreadyExists() {
        Long userId = 1L;

        BusinessCreateRequest request = createRequest();

        when(businessRepository.existsByUserId(userId))
                .thenReturn(true);

        assertThatThrownBy(() ->
                businessService.createBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(
                                        ErrorCode.BUSINESS_ALREADY_EXISTS
                                )
                );

        verify(businessRepository, never())
                .save(any(Business.class));

        verifyNoInteractions(
                referenceApi,
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );
    }

    // 유효하지 않은 지역
    @Test
    void createBusinessThrowsExceptionWhenRegionIsInvalid() {
        Long userId = 1L;

        BusinessCreateRequest request = createRequest();

        when(businessRepository.existsByUserId(userId))
                .thenReturn(false);

        when(referenceApi.existsActiveRegion(request.regionId()))
                .thenReturn(false);

        assertThatThrownBy(() ->
                businessService.createBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.INVALID_REGION)
                );

        verify(businessRepository, never())
                .save(any(Business.class));

        verify(referenceApi, never())
                .existsAllSupportCategories(any());

        verify(referenceApi, never())
                .existsAllTargetTypes(any());

        verifyNoInteractions(
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );
    }

    // 유효하지 않은 관심 지원 분야
    @Test
    void createBusinessThrowsExceptionWhenSupportCategoryIsInvalid() {
        Long userId = 1L;

        BusinessCreateRequest request = createRequest();

        when(businessRepository.existsByUserId(userId))
                .thenReturn(false);

        when(referenceApi.existsActiveRegion(request.regionId()))
                .thenReturn(true);

        when(referenceApi.existsAllSupportCategories(
                request.supportCategoryIds()))
                .thenReturn(false);

        assertThatThrownBy(() ->
                businessService.createBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(
                                        ErrorCode.INVALID_SUPPORT_CATEGORY
                                )
                );

        verify(businessRepository, never())
                .save(any(Business.class));

        verify(referenceApi, never())
                .existsAllTargetTypes(any());

        verifyNoInteractions(
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );
    }

    // 유효하지 않은 지원 대상
    @Test
    void createBusinessThrowsExceptionWhenTargetTypeIsInvalid() {
        Long userId = 1L;

        BusinessCreateRequest request = createRequest();

        when(businessRepository.existsByUserId(userId))
                .thenReturn(false);

        when(referenceApi.existsActiveRegion(request.regionId()))
                .thenReturn(true);

        when(referenceApi.existsAllSupportCategories(
                request.supportCategoryIds()))
                .thenReturn(true);

        when(referenceApi.existsAllTargetTypes(
                request.targetTypeIds()))
                .thenReturn(false);

        assertThatThrownBy(() ->
                businessService.createBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.INVALID_TARGET_TYPE)
                );

        verify(businessRepository, never())
                .save(any(Business.class));

        verifyNoInteractions(
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );
    }

    // 사업체 정상 조회
    @Test
    void getBusinessSuccess() {
        Long userId = 1L;

        Business business = createExistingBusiness(userId);

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.of(business));

        when(businessInterestCategoryRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        new BusinessInterestCategory(100L, (byte) 1),
                        new BusinessInterestCategory(100L, (byte) 2)
                ));

        when(businessTargetTypeRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        new BusinessTargetType(100L, (byte) 1),
                        new BusinessTargetType(100L, (byte) 2)
                ));

        BusinessResponse response =
                businessService.getBusiness(userId);

        assertThat(response.businessId()).isEqualTo(100L);
        assertThat(response.businessName()).isEqualTo("테스트 사업체");

        assertThat(response.supportCategoryIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        assertThat(response.targetTypeIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        verifyNoInteractions(referenceApi);
    }

    // 존재하지 않는 사업체 조회
    @Test
    void getBusinessThrowsExceptionWhenNotFound() {
        Long userId = 1L;

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                businessService.getBusiness(userId))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.BUSINESS_NOT_FOUND)
                );

        verifyNoInteractions(
                referenceApi,
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );
    }

    // 사업체 수정 및 차집합 처리
    @Test
    void updateBusinessSuccessWithChangedCategoriesAndTargetTypes() {
        Long userId = 1L;

        Business business = createExistingBusiness(userId);

        BusinessUpdateRequest request = updateRequest(
                Set.of((byte) 1, (byte) 3),
                Set.of((byte) 2, (byte) 3)
        );

        BusinessInterestCategory existingCategory1 =
                new BusinessInterestCategory(100L, (byte) 1);

        BusinessInterestCategory existingCategory2 =
                new BusinessInterestCategory(100L, (byte) 2);

        BusinessTargetType existingTargetType1 =
                new BusinessTargetType(100L, (byte) 1);

        BusinessTargetType existingTargetType2 =
                new BusinessTargetType(100L, (byte) 2);

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.of(business));

        mockValidReferences(
                request.regionId(),
                request.supportCategoryIds(),
                request.targetTypeIds()
        );

        when(businessInterestCategoryRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        existingCategory1,
                        existingCategory2
                ));

        when(businessTargetTypeRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        existingTargetType1,
                        existingTargetType2
                ));

        BusinessResponse response =
                businessService.updateBusiness(userId, request);

        assertThat(response.businessName())
                .isEqualTo("수정된 사업체");

        assertThat(response.employeeCount()).isEqualTo(7);

        assertThat(business.getBusinessName())
                .isEqualTo("수정된 사업체");

        assertThat(response.supportCategoryIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 3);

        assertThat(response.targetTypeIds())
                .containsExactlyInAnyOrder((byte) 2, (byte) 3);

        verify(businessInterestCategoryRepository)
                .deleteAll(List.of(existingCategory2));

        verify(businessInterestCategoryRepository)
                .saveAll(interestCategoryCaptor.capture());

        assertThat(interestCategoryCaptor.getValue())
                .extracting(category ->
                        category.getId().getSupportCategoryId())
                .containsExactly((byte) 3);

        verify(businessTargetTypeRepository)
                .deleteAll(List.of(existingTargetType1));

        verify(businessTargetTypeRepository)
                .saveAll(targetTypeCaptor.capture());

        assertThat(targetTypeCaptor.getValue())
                .extracting(targetType ->
                        targetType.getId().getTargetTypeId())
                .containsExactly((byte) 3);

        verify(businessRepository, never())
                .save(any(Business.class));

        verify(businessRepository).flush();
    }

    // 관심 지원 분야 및 지원 대상 변경 없음
    @Test
    void updateBusinessDoesNotChangeExistingMappings() {
        Long userId = 1L;

        Business business = createExistingBusiness(userId);

        BusinessUpdateRequest request = updateRequest(
                Set.of((byte) 1, (byte) 2),
                Set.of((byte) 1, (byte) 2)
        );

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.of(business));

        mockValidReferences(
                request.regionId(),
                request.supportCategoryIds(),
                request.targetTypeIds()
        );

        when(businessInterestCategoryRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        new BusinessInterestCategory(100L, (byte) 1),
                        new BusinessInterestCategory(100L, (byte) 2)
                ));

        when(businessTargetTypeRepository
                .findAllById_BusinessId(100L))
                .thenReturn(List.of(
                        new BusinessTargetType(100L, (byte) 1),
                        new BusinessTargetType(100L, (byte) 2)
                ));

        BusinessResponse response =
                businessService.updateBusiness(userId, request);

        assertThat(response.supportCategoryIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        assertThat(response.targetTypeIds())
                .containsExactlyInAnyOrder((byte) 1, (byte) 2);

        verify(businessInterestCategoryRepository)
                .deleteAll(List.of());

        verify(businessInterestCategoryRepository)
                .saveAll(List.of());

        verify(businessTargetTypeRepository)
                .deleteAll(List.of());

        verify(businessTargetTypeRepository)
                .saveAll(List.of());

        verify(businessRepository).flush();
    }

    // 존재하지 않는 사업체 수정
    @Test
    void updateBusinessThrowsExceptionWhenNotFound() {
        Long userId = 1L;

        BusinessUpdateRequest request = updateRequest(
                Set.of((byte) 1),
                Set.of((byte) 1)
        );

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                businessService.updateBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.BUSINESS_NOT_FOUND)
                );

        verifyNoInteractions(
                referenceApi,
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );

        verify(businessRepository, never()).flush();
    }

    // 유효하지 않은 지역으로 사업체 수정
    @Test
    void updateBusinessThrowsExceptionWhenRegionIsInvalid() {
        Long userId = 1L;

        Business business = createExistingBusiness(userId);

        BusinessUpdateRequest request = updateRequest(
                Set.of((byte) 1),
                Set.of((byte) 1)
        );

        when(businessRepository.findByUserId(userId))
                .thenReturn(Optional.of(business));

        when(referenceApi.existsActiveRegion(request.regionId()))
                .thenReturn(false);

        assertThatThrownBy(() ->
                businessService.updateBusiness(userId, request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.INVALID_REGION)
                );

        assertThat(business.getBusinessName())
                .isEqualTo("테스트 사업체");

        assertThat(business.getEmployeeCount()).isEqualTo(5);

        verifyNoInteractions(
                businessInterestCategoryRepository,
                businessTargetTypeRepository
        );

        verify(businessRepository, never()).flush();
    }

    // 테스트용 등록 요청 DTO
    private BusinessCreateRequest createRequest() {
        return new BusinessCreateRequest(
                (short) 1,
                "테스트 사업체",
                BusinessFormCode.INDIVIDUAL,
                "56111",
                "한식 음식점업",
                LocalDate.of(2020, 1, 1),
                5,
                AnnualRevenueBand.UNDER_100_MILLION,
                Set.of((byte) 1, (byte) 2),
                Set.of((byte) 1, (byte) 2)
        );
    }

    // 테스트용 수정 요청 DTO
    private BusinessUpdateRequest updateRequest(
            Set<Byte> supportCategoryIds,
            Set<Byte> targetTypeIds
    ) {
        return new BusinessUpdateRequest(
                (short) 1,
                "수정된 사업체",
                BusinessFormCode.INDIVIDUAL,
                "56111",
                "한식 음식점업",
                LocalDate.of(2020, 1, 1),
                7,
                AnnualRevenueBand.UNDER_100_MILLION,
                supportCategoryIds,
                targetTypeIds
        );
    }

    // 테스트용 기존 사업체 Entity
    private Business createExistingBusiness(Long userId) {
        Business business = new Business(
                userId,
                (short) 1,
                "테스트 사업체",
                BusinessFormCode.INDIVIDUAL,
                "56111",
                "한식 음식점업",
                LocalDate.of(2020, 1, 1),
                5,
                AnnualRevenueBand.UNDER_100_MILLION
        );

        ReflectionTestUtils.setField(
                business,
                "businessId",
                100L
        );

        return business;
    }

    // 참조 ID 검증 성공 설정
    private void mockValidReferences(
            Short regionId,
            Set<Byte> supportCategoryIds,
            Set<Byte> targetTypeIds
    ) {
        when(referenceApi.existsActiveRegion(regionId))
                .thenReturn(true);

        when(referenceApi.existsAllSupportCategories(
                supportCategoryIds))
                .thenReturn(true);

        when(referenceApi.existsAllTargetTypes(targetTypeIds))
                .thenReturn(true);
    }
}