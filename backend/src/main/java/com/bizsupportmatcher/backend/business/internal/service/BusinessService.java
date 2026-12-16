package com.bizsupportmatcher.backend.business.internal.service;

import com.bizsupportmatcher.backend.business.internal.domain.Business;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BusinessService {

    private final BusinessRepository businessRepository;

    private final BusinessInterestCategoryRepository
            businessInterestCategoryRepository;

    private final BusinessTargetTypeRepository
            businessTargetTypeRepository;

    private final ReferenceApi referenceApi;

    // 사업체 등록
    @Transactional
    public BusinessResponse createBusiness(
            Long userId,
            BusinessCreateRequest request
    ) {
        if (businessRepository.existsByUserId(userId)) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ALREADY_EXISTS
            );
        }

        validateReferenceIds(
                request.regionId(),
                request.supportCategoryIds(),
                request.targetTypeIds()
        );

        Business business = new Business(
                userId,
                request.regionId(),
                request.businessName(),
                request.businessFormCode(),
                request.industryCode(),
                request.industryName(),
                request.businessStartDate(),
                request.employeeCount(),
                request.annualRevenueBand()
        );

        Business savedBusiness =
                businessRepository.save(business);

        Long businessId = savedBusiness.getBusinessId();

        List<BusinessInterestCategory> interestCategories =
                request.supportCategoryIds().stream()
                        .map(categoryId ->
                                new BusinessInterestCategory(
                                        businessId,
                                        categoryId
                                )
                        )
                        .toList();

        businessInterestCategoryRepository.saveAll(
                interestCategories
        );

        List<BusinessTargetType> targetTypes =
                request.targetTypeIds().stream()
                        .map(targetTypeId ->
                                new BusinessTargetType(
                                        businessId,
                                        targetTypeId
                                )
                        )
                        .toList();

        businessTargetTypeRepository.saveAll(targetTypes);

        return BusinessResponse.from(
                savedBusiness,
                request.supportCategoryIds(),
                request.targetTypeIds()
        );
    }

    // 사업체 조회
    public BusinessResponse getBusiness(Long userId) {

        Business business = businessRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.BUSINESS_NOT_FOUND
                        )
                );

        Long businessId = business.getBusinessId();

        Set<Byte> supportCategoryIds =
                businessInterestCategoryRepository
                        .findAllById_BusinessId(businessId)
                        .stream()
                        .map(category ->
                                category.getId()
                                        .getSupportCategoryId()
                        )
                        .collect(Collectors.toSet());

        Set<Byte> targetTypeIds =
                businessTargetTypeRepository
                        .findAllById_BusinessId(businessId)
                        .stream()
                        .map(targetType ->
                                targetType.getId()
                                        .getTargetTypeId()
                        )
                        .collect(Collectors.toSet());

        return BusinessResponse.from(
                business,
                supportCategoryIds,
                targetTypeIds
        );
    }

    // 사업체 수정
    @Transactional
    public BusinessResponse updateBusiness(
            Long userId,
            BusinessUpdateRequest request
    ) {
        Business business = businessRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.BUSINESS_NOT_FOUND
                        )
                );

        validateReferenceIds(
                request.regionId(),
                request.supportCategoryIds(),
                request.targetTypeIds()
        );

        business.update(
                request.regionId(),
                request.businessName(),
                request.businessFormCode(),
                request.industryCode(),
                request.industryName(),
                request.businessStartDate(),
                request.employeeCount(),
                request.annualRevenueBand()
        );

        Long businessId = business.getBusinessId();

        updateInterestCategories(
                businessId,
                request.supportCategoryIds()
        );

        updateTargetTypes(
                businessId,
                request.targetTypeIds()
        );

        businessRepository.flush();

        return BusinessResponse.from(
                business,
                request.supportCategoryIds(),
                request.targetTypeIds()
        );
    }

    // 참조 ID 유효성 검증
    private void validateReferenceIds(
            Short regionId,
            Set<Byte> supportCategoryIds,
            Set<Byte> targetTypeIds
    ) {
        if (!referenceApi.existsActiveRegion(regionId)) {
            throw new BusinessException(
                    ErrorCode.INVALID_REGION
            );
        }

        if (!referenceApi.existsAllSupportCategories(
                supportCategoryIds
        )) {
            throw new BusinessException(
                    ErrorCode.INVALID_SUPPORT_CATEGORY
            );
        }

        if (!referenceApi.existsAllTargetTypes(targetTypeIds)) {
            throw new BusinessException(
                    ErrorCode.INVALID_TARGET_TYPE
            );
        }
    }

    // 관심 지원 분야 수정
    private void updateInterestCategories(
            Long businessId,
            Set<Byte> requestedCategoryIds
    ) {
        List<BusinessInterestCategory> existingCategories =
                businessInterestCategoryRepository
                        .findAllById_BusinessId(businessId);

        Set<Byte> existingCategoryIds =
                existingCategories.stream()
                        .map(category ->
                                category.getId()
                                        .getSupportCategoryId()
                        )
                        .collect(Collectors.toSet());

        List<BusinessInterestCategory> categoriesToDelete =
                existingCategories.stream()
                        .filter(category ->
                                !requestedCategoryIds.contains(
                                        category.getId()
                                                .getSupportCategoryId()
                                )
                        )
                        .toList();

        List<BusinessInterestCategory> categoriesToAdd =
                requestedCategoryIds.stream()
                        .filter(categoryId ->
                                !existingCategoryIds.contains(categoryId)
                        )
                        .map(categoryId ->
                                new BusinessInterestCategory(
                                        businessId,
                                        categoryId
                                )
                        )
                        .toList();

        businessInterestCategoryRepository.deleteAll(
                categoriesToDelete
        );

        businessInterestCategoryRepository.saveAll(
                categoriesToAdd
        );
    }

    // 지원 대상 유형 수정
    private void updateTargetTypes(
            Long businessId,
            Set<Byte> requestedTargetTypeIds
    ) {
        List<BusinessTargetType> existingTargetTypes =
                businessTargetTypeRepository
                        .findAllById_BusinessId(businessId);

        Set<Byte> existingTargetTypeIds =
                existingTargetTypes.stream()
                        .map(targetType ->
                                targetType.getId()
                                        .getTargetTypeId()
                        )
                        .collect(Collectors.toSet());

        List<BusinessTargetType> targetTypesToDelete =
                existingTargetTypes.stream()
                        .filter(targetType ->
                                !requestedTargetTypeIds.contains(
                                        targetType.getId()
                                                .getTargetTypeId()
                                )
                        )
                        .toList();

        List<BusinessTargetType> targetTypesToAdd =
                requestedTargetTypeIds.stream()
                        .filter(targetTypeId ->
                                !existingTargetTypeIds.contains(targetTypeId)
                        )
                        .map(targetTypeId ->
                                new BusinessTargetType(
                                        businessId,
                                        targetTypeId
                                )
                        )
                        .toList();

        businessTargetTypeRepository.deleteAll(
                targetTypesToDelete
        );

        businessTargetTypeRepository.saveAll(
                targetTypesToAdd
        );
    }
}