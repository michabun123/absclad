package com.mnjlabs.sclad.dto.request;

import com.mnjlabs.sclad.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code password} is optional: leave empty to keep the current one. */
public record UserUpdateRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotNull Role role,
        boolean enabled,
        @Size(min = 8, max = 100) String password
) {
}
