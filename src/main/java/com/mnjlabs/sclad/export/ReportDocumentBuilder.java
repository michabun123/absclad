package com.mnjlabs.sclad.export;

import com.mnjlabs.sclad.config.TallyProperties;
import com.mnjlabs.sclad.dto.response.TallyLineResponse;
import com.mnjlabs.sclad.dto.response.TallyRemarkResponse;
import com.mnjlabs.sclad.dto.response.TallyReportResponse;
import com.mnjlabs.sclad.service.PhotoService;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

/** Turns a report into a translated {@link ReportDocument} (labels from {@code messages_*.properties}). */
@Component
public class ReportDocumentBuilder {

    /** The paper form has 10 count columns and room for about 8 lines: keep the printout looking like it. */
    static final int MIN_ROWS = 8;
    static final int MIN_REMARK_ROWS = 3;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MessageSource messages;
    private final TallyProperties props;
    private final Clock clock;

    public ReportDocumentBuilder(MessageSource messages, TallyProperties props, Clock clock) {
        this.messages = messages;
        this.props = props;
        this.clock = clock;
    }

    public ReportDocument build(TallyReportResponse r, Locale locale) {
        return build(r, List.of(), locale);
    }

    public ReportDocument build(TallyReportResponse r, List<PhotoService.Image> images, Locale locale) {
        Labels l = new Labels(messages, locale);
        boolean rtl = "he".equals(locale.getLanguage());

        String direction = l.get("label.direction." + r.direction().name());
        String title = l.get("label.title");
        String subtitle = "TALLY REPORT · " + r.direction().name() + " · " + direction;
        String status = l.get("label.status." + r.status().name()) + " #" + r.id();
        String page = r.pageNumber() == null ? ""
                : l.get("label.page") + " " + r.pageNumber() + (r.pageCount() == null ? "" : " / " + r.pageCount());

        List<ReportDocument.Field> header = List.of(
                field(l, "vesselName", r.vesselName()),
                field(l, "workManager", r.workManager()),
                field(l, "containerNumber", r.containerNumber()),
                field(l, "storekeeperName", r.storekeeperName()),
                field(l, "containerSize", r.containerSize()),
                field(l, "customer", r.customer()),
                field(l, "forkliftOperators", r.forkliftOperators()),
                field(l, "seal1", r.seal1()),
                field(l, "seal2", r.seal2()),
                field(l, "workers", r.workers()),
                field(l, "manifest", r.manifest()),
                field(l, "gush", r.gush()),
                field(l, "unloadingDate", date(r.unloadingDate())));

        List<TallyLineResponse> lines = r.lines() == null ? List.of() : r.lines();
        int widest = lines.stream().mapToInt(x -> x.counts() == null ? 0 : x.counts().size()).max().orElse(0);
        int countColumns = Math.min(props.maxColumns(), Math.max(props.minColumns(), widest));

        List<String> lineHeaders = new ArrayList<>(List.of(l.get("label.lineNo"), l.get("label.packageType"),
                l.get("label.marks"), l.get("label.qtyPerLoad")));
        for (int i = 1; i <= countColumns; i++) {
            lineHeaders.add(String.valueOf(i));
        }
        lineHeaders.add(l.get("label.total"));
        lineHeaders.add(l.get("label.pallets"));

        List<List<String>> lineRows = new ArrayList<>();
        int lastLineNo = 0;
        for (TallyLineResponse line : lines) {
            List<String> row = new ArrayList<>(List.of(String.valueOf(line.lineNo()), nvl(line.packageType()),
                    nvl(line.marks()), nvl(line.qtyPerLoad())));
            for (int i = 0; i < countColumns; i++) {
                row.add(line.counts() != null && i < line.counts().size() ? nvl(line.counts().get(i)) : "");
            }
            row.add(String.valueOf(line.total()));
            row.add(nvl(line.pallets()));
            lineRows.add(row);
            lastLineNo = Math.max(lastLineNo, line.lineNo());
        }
        while (lineRows.size() < MIN_ROWS) {
            List<String> blank = new ArrayList<>();
            blank.add(String.valueOf(++lastLineNo));
            Stream.generate(() -> "").limit(lineHeaders.size() - 1L).forEach(blank::add);
            lineRows.add(blank);
        }
        List<String> totalsRow = new ArrayList<>();
        totalsRow.add(l.get("label.total"));
        Stream.generate(() -> "").limit(lineHeaders.size() - 3L).forEach(totalsRow::add);
        totalsRow.add(String.valueOf(r.totalPackages()));
        totalsRow.add(String.valueOf(r.totalPallets()));

        List<List<String>> remarkRows = new ArrayList<>();
        List<TallyRemarkResponse> remarks = r.remarks() == null ? List.of() : r.remarks();
        remarks.forEach(x -> remarkRows.add(List.of(String.valueOf(x.lineNo()), nvl(x.damageRemark()), nvl(x.quantityRemark()))));
        while (remarkRows.size() < MIN_REMARK_ROWS) {
            remarkRows.add(List.of(String.valueOf(remarkRows.size() + 1), "", ""));
        }

        List<ReportDocument.Field> closing = List.of(
                field(l, "startTime", time(r.startTime())),
                field(l, "endTime", time(r.endTime())),
                field(l, "signature", r.signature()),
                field(l, "closedByName", r.closedByName()),
                field(l, "closedDate", date(r.closedDate())),
                field(l, "cleaningDone", yesNo(l, r.cleaningDone())),
                field(l, "hazmatLabelsRemoved", yesNo(l, r.hazmatLabelsRemoved())),
                field(l, "weighed", yesNo(l, r.weighed())),
                field(l, "sorted", yesNo(l, r.sorted())));

        String by = Objects.requireNonNullElse(r.updatedBy(), Objects.requireNonNullElse(r.createdBy(), ""));
        String footer = l.get("label.generated", LocalDateTime.now(clock).format(STAMP), by);

        List<ReportDocument.Photo> photos = images.stream().map(img -> new ReportDocument.Photo(
                photoCaption(l, img, remarks), img.contentType(), img.data(), img.width(), img.height())).toList();

        return new ReportDocument(rtl, title, subtitle, status, page, header, List.copyOf(lineHeaders), lineRows,
                totalsRow, countColumns, l.get("label.remarks"),
                List.of(l.get("label.serial"), l.get("label.damageRemarks"), l.get("label.quantityRemarks")),
                remarkRows, l.get("label.closing"), closing, footer, l.get("label.photos"), photos);
    }

    /** "Line 2 · torn carton": the photo's own caption, else the damage remark of the same line. */
    static String photoCaption(Labels l, PhotoService.Image img, List<TallyRemarkResponse> remarks) {
        String text = img.caption();
        if ((text == null || text.isBlank()) && img.lineNo() != null) {
            text = remarks.stream().filter(x -> x.lineNo() == img.lineNo() && x.damageRemark() != null)
                    .map(TallyRemarkResponse::damageRemark).findFirst().orElse(null);
        }
        String line = img.lineNo() == null ? "" : l.get("label.serial") + " " + img.lineNo();
        return Stream.of(line, text).filter(x -> x != null && !x.isBlank()).collect(java.util.stream.Collectors.joining(" · "));
    }

    private static ReportDocument.Field field(Labels l, String key, String value) {
        return new ReportDocument.Field(l.get("label." + key), nvl(value));
    }

    private static String yesNo(Labels l, Boolean b) {
        return b == null ? "" : l.get(b ? "label.yes" : "label.no");
    }

    private static String date(LocalDate d) {
        return d == null ? "" : d.format(DATE);
    }

    private static String time(LocalTime t) {
        return t == null ? "" : t.format(TIME);
    }

    private static String nvl(Object o) {
        return o == null ? "" : o.toString();
    }

    record Labels(MessageSource messages, Locale locale) {
        String get(String key, Object... args) {
            return messages.getMessage(key, args, key, locale);
        }
    }
}
