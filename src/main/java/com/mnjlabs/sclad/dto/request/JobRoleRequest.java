package com.mnjlabs.sclad.dto.request;

import com.mnjlabs.sclad.domain.ReportField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * @param icon        Material Symbols name (lower case, digits, underscore), e.g. {@code forklift}
 * @param reportField which people field of the report suggests employees with this role; null = none
 */
public record JobRoleRequest(
        @NotBlank @Size(max = 60) String name,
        @Size(max = 40) @Pattern(regexp = "[a-z0-9_]*", message = "{error.icon}") String icon,
        ReportField reportField,
        Integer sortOrder,
        Boolean active
) {
}
