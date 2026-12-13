package com.mnjlabs.sclad.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record EmployeeRequest(
        @NotBlank @Size(max = 100) String fullName,
        @Size(max = 30) @Pattern(regexp = "[0-9+() -]*", message = "{error.phone}") String phone,
        @Size(max = 20) List<Long> roleIds,
        Boolean active
) {
}
