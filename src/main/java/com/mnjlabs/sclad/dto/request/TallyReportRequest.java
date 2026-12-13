package com.mnjlabs.sclad.dto.request;

import com.mnjlabs.sclad.domain.Direction;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record TallyReportRequest(
        @NotNull Direction direction,
        @Positive Integer pageNumber,
        @Positive Integer pageCount,
        @Size(max = 100) String vesselName,
        @Size(max = 200) String workManager,
        @NotBlank @Size(max = 20) String containerNumber,
        @Size(max = 200) String storekeeperName,
        @Size(max = 20) String containerSize,
        @Size(max = 100) String customer,
        @Size(max = 500) String forkliftOperators,
        @Size(max = 50) String seal1,
        @Size(max = 50) String seal2,
        @Size(max = 500) String workers,
        @Size(max = 50) String manifest,
        @Size(max = 50) String gush,
        LocalDate unloadingDate,
        LocalTime startTime,
        LocalTime endTime,
        @Size(max = 100) String signature,
        Boolean cleaningDone,
        @Size(max = 100) String closedByName,
        LocalDate closedDate,
        Boolean hazmatLabelsRemoved,
        Boolean weighed,
        Boolean sorted,
        @Size(max = 15) List<@Valid TallyLineRequest> lines,
        @Size(max = 50) List<@Valid TallyRemarkRequest> remarks
) {
}
