package com.mnjlabs.sclad;

import com.mnjlabs.sclad.domain.Direction;
import com.mnjlabs.sclad.dto.request.TallyLineRequest;
import com.mnjlabs.sclad.dto.request.TallyRemarkRequest;
import com.mnjlabs.sclad.dto.request.TallyReportRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public final class TestData {

    private TestData() {
    }

    public static TallyReportRequest request(LocalTime start, LocalTime end, String closedBy, List<TallyLineRequest> lines) {
        return new TallyReportRequest(Direction.IMPORT, 1, 2, "MSC AURORA", "Dani", "msku1234567", "Yossi",
                "40'", "ACME", "Avi", "S-1", "S-2", "3", "M-77", "G-1", LocalDate.of(2026, 12, 5),
                start, end, "Yossi", true, closedBy, null, false, true, false,
                lines, List.of(new TallyRemarkRequest(2, "קרטון קרוע", null)));
    }

    public static TallyReportRequest validRequest() {
        return request(LocalTime.of(8, 0), LocalTime.of(10, 30), "Yossi",
                List.of(line(1, 10, 10, 5), line(2, 7)));
    }

    public static TallyLineRequest line(int no, Integer... counts) {
        return new TallyLineRequest(no, "CASE", "ACME/" + no, Arrays.asList(counts), 15, 1);
    }
}
