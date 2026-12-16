package com.bizsupportmatcher.backend.reference;

import java.util.Set;

public interface ReferenceApi {

    boolean existsActiveRegion(Short regionId);

    boolean existsAllSupportCategories(Set<Byte> supportCategoryIds);

    boolean existsAllTargetTypes(Set<Byte> targetTypeIds);
}