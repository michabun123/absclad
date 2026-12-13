package com.mnjlabs.sclad.dto.response;

import java.util.List;

public record TallyLineResponse(
        int lineNo,
        String packageType,
        String marks,
        List<Integer> counts,
        int total,
        int loads,
        Integer qtyPerLoad,
        Integer pallets
) {
}
