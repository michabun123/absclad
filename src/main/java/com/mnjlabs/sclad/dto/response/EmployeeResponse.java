package com.mnjlabs.sclad.dto.response;

import com.mnjlabs.sclad.domain.Employee;
import com.mnjlabs.sclad.domain.JobRole;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record EmployeeResponse(Long id, String fullName, String phone, boolean active, List<Long> roleIds,
                               Instant createdAt) {

    public static EmployeeResponse of(Employee e) {
        List<Long> roles = e.getRoles().stream()
                .sorted(Comparator.comparingInt(JobRole::getSortOrder).thenComparing(JobRole::getName))
                .map(JobRole::getId).toList();
        return new EmployeeResponse(e.getId(), e.getFullName(), e.getPhone(), e.isActive(), roles, e.getCreatedAt());
    }
}
