package com.mnjlabs.sclad.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** {@code code} is used on create only — it is stored on report lines and never changes afterwards. */
public record PackageTypeRequest(
        @NotBlank @Size(max = 20) @Pattern(regexp = "[A-Za-z0-9_-]+", message = "{error.code}") String code,
        @Size(max = 60) String name,
        @Size(max = 60) String nameEn,
        @Size(max = 60) String nameRu,
        @Size(max = 40) @Pattern(regexp = "[a-z0-9_]*", message = "{error.icon}") String icon,
        Integer sortOrder,
        Boolean active
) {
}
