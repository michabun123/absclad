package com.mnjlabs.sclad.dto.response;

import com.mnjlabs.sclad.domain.JobRole;
import com.mnjlabs.sclad.domain.ReportField;

public record JobRoleResponse(Long id, String name, String icon, ReportField reportField, int sortOrder,
                              boolean active, long employees) {

    public static JobRoleResponse of(JobRole r, long employees) {
        return new JobRoleResponse(r.getId(), r.getName(), r.getIcon(), r.getReportField(), r.getSortOrder(),
                r.isActive(), employees);
    }
}
