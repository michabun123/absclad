package com.mnjlabs.sclad.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TallyLineRequest(
        @Min(1) @Max(15) int lineNo,
        @Size(max = 50) String packageType,
        @Size(max = 255) String marks,
        @Size(max = 100) List<@PositiveOrZero Integer> counts,
        @jakarta.validation.constraints.Positive Integer qtyPerLoad,
        @PositiveOrZero Integer pallets
) {
}
