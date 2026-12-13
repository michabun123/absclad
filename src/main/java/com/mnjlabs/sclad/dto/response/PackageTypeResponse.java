package com.mnjlabs.sclad.dto.response;

import com.mnjlabs.sclad.domain.PackageType;

public record PackageTypeResponse(Long id, String code, String name, String nameEn, String nameRu, String icon, Integer defaultQty,
                                  int sortOrder, boolean active) {

    public static PackageTypeResponse of(PackageType p) {
        return new PackageTypeResponse(p.getId(), p.getCode(), p.getName(), p.getNameEn(), p.getNameRu(), p.getIcon(), p.getDefaultQty(),
                p.getSortOrder(), p.isActive());
    }
}
