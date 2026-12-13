package com.mnjlabs.sclad.dto.request;

import com.mnjlabs.sclad.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "[A-Za-z0-9._-]+") String username,
        @NotBlank @Size(max = 100) String fullName,
        @NotNull Role role,
        @NotBlank @Size(min = 8, max = 100) String password
) {
}
