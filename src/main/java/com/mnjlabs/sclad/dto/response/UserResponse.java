package com.mnjlabs.sclad.dto.response;

import com.mnjlabs.sclad.domain.AppUser;
import com.mnjlabs.sclad.domain.Role;

import java.time.Instant;

public record UserResponse(Long id, String username, String fullName, Role role, boolean enabled, Instant createdAt) {

    public static UserResponse of(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }
}
