package com.mnjlabs.sclad.export;

import com.mnjlabs.sclad.config.TallyProperties;
import com.mnjlabs.sclad.domain.Direction;
import com.mnjlabs.sclad.domain.ReportStatus;
import com.mnjlabs.sclad.dto.response.TallyLineResponse;
import com.mnjlabs.sclad.dto.response.TallyRemarkResponse;
import com.mnjlabs.sclad.dto.response.TallyReportResponse;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class ReportDocumentBuilderTest {

    private final ReportDocumentBuilder builder;

    ReportDocumentBuilderTest() {
        ResourceBundleMessageSource messages = new ResourceBundleMessageSource();
        messages.setBasename("messages");
        messages.setDefaultEncoding("UTF-8");
        messages.setFallbackToSystemLocale(false);
        builder = new ReportDocumentBuilder(messages,
                new TallyProperties(15, 10, 40, "Asia/Jerusalem", 30),
                Clock.fixed(Instant.parse("2026-12-07T07:30:00Z"), ZoneId.of("Asia/Jerusalem")));
    }

    @Test
    void keepsThePaperLayoutForASmallReport() {
        ReportDocument d = builder.build(report(List.of(line(1, 15, 15, 10))), Locale.forLanguageTag("he"));

        assertThat(d.rtl()).isTrue();
        assertThat(d.title()).isEqualTo("דוח טאלי");
        assertThat(d.countColumns()).isEqualTo(10);                      // min columns, like the paper form
        assertThat(d.lineHeaders()).hasSize(4 + 10 + 2);
        assertThat(d.lineRows()).hasSize(ReportDocumentBuilder.MIN_ROWS);  // padded with blank numbered rows
        assertThat(d.lineRows().get(0)).startsWith("1", "CASE", "ACME/1", "15", "15", "15", "10");
        assertThat(d.lineRows().get(1).get(0)).isEqualTo("2");
        assertThat(d.totalsRow()).hasSize(d.lineHeaders().size()).endsWith("40", "3");
        assertThat(d.remarkRows()).hasSize(ReportDocumentBuilder.MIN_REMARK_ROWS);
        assertThat(d.footer()).contains("07/12/2026 09:30", "clerk1");
    }

    @Test
    void growsColumnsForLongLinesAndUsesTheRequestLanguage() {
        List<Integer> many = Collections.nCopies(25, 15);
        ReportDocument d = builder.build(report(List.of(new TallyLineResponse(1, "PAL", null, many, 375, 25, 15, 25))),
                Locale.ENGLISH);

        assertThat(d.rtl()).isFalse();
        assertThat(d.countColumns()).isEqualTo(25);
        assertThat(d.subtitle()).isEqualTo("TALLY REPORT · IMPORT · Import");
        assertThat(d.header()).anySatisfy(f -> {
            assertThat(f.label()).isEqualTo("Unloading date");
            assertThat(f.value()).isEqualTo("05/12/2026");
        });
        assertThat(d.closing()).anySatisfy(f -> {
            assertThat(f.label()).isEqualTo("Cleaning done");
            assertThat(f.value()).isEqualTo("Yes");
        });
    }

    @Test
    void filenameIsAsciiSafe() {
        TallyReportResponse r = report(List.of());
        assertThat(ReportExportService.filename(r, ExportFormat.PDF)).isEqualTo("tally-MSKU1234567-7.pdf");
        assertThat(ExportFormat.from(null)).isEqualTo(ExportFormat.PDF);
        assertThat(ExportFormat.from("docx")).isEqualTo(ExportFormat.DOCX);
    }

    private static TallyLineResponse line(int no, Integer... counts) {
        List<Integer> c = List.of(counts);
        return new TallyLineResponse(no, "CASE", "ACME/" + no, c, c.stream().mapToInt(Integer::intValue).sum(), c.size(), 15, c.size());
    }

    private static TallyReportResponse report(List<TallyLineResponse> lines) {
        int total = lines.stream().mapToInt(TallyLineResponse::total).sum();
        int pallets = lines.stream().mapToInt(l -> l.pallets() == null ? 0 : l.pallets()).sum();
        return new TallyReportResponse(7L, Direction.IMPORT, ReportStatus.DRAFT, 1, 1, "MSC AURORA", "Dani",
                "MSKU1234567", "Yossi", "40'", "ACME", "Avi", "S-1", "S-2", "3", "M-77", "G-1",
                LocalDate.of(2026, 12, 5), LocalTime.of(8, 0), null, null, true, null, null, null, null, null,
                lines, List.of(new TallyRemarkResponse(1, "קרטון קרוע", null)), total, pallets,
                Instant.parse("2026-12-07T07:00:00Z"), Instant.parse("2026-12-07T07:20:00Z"), "clerk1", "clerk1");
    }
}
