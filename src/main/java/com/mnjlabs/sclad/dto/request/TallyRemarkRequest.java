package com.mnjlabs.sclad.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record TallyRemarkRequest(
        @Min(1) int lineNo,
        @Size(max = 500) String damageRemark,
        @Size(max = 500) String quantityRemark
) {
}
