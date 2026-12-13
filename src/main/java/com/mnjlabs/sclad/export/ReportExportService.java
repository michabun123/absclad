package com.mnjlabs.sclad.export;

import com.mnjlabs.sclad.dto.response.TallyReportResponse;
import com.mnjlabs.sclad.service.PhotoService;
import com.mnjlabs.sclad.service.TallyReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Exports a tally report as PDF or Word, in the caller's language. */
@Service
public class ReportExportService {

    private static final Logger log = LoggerFactory.getLogger(ReportExportService.class);

    private final TallyReportService reports;
    private final PhotoService photos;
    private final ReportDocumentBuilder builder;
    private final Map<ExportFormat, ReportExporter> exporters = new EnumMap<>(ExportFormat.class);

    public ReportExportService(TallyReportService reports, PhotoService photos, ReportDocumentBuilder builder,
                               List<ReportExporter> exporters) {
        this.reports = reports;
        this.photos = photos;
        this.builder = builder;
        exporters.forEach(e -> this.exporters.put(e.format(), e));
    }

    public ExportedFile export(Long id, ExportFormat format, Locale locale) {
        TallyReportResponse report = reports.get(id);
        ReportExporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new IllegalStateException("No exporter for " + format);
        }
        long start = System.nanoTime();
        List<PhotoService.Image> images = photos.forExport(id);
        byte[] content = exporter.export(builder.build(report, images, locale));
        log.info("Exported tally report {} as {} ({} bytes, {} photos, {} ms, locale {})", id, format, content.length,
                images.size(), (System.nanoTime() - start) / 1_000_000, locale.getLanguage());
        return new ExportedFile(filename(report, format), format.contentType(), content);
    }

    /** e.g. {@code tally-MSCU1234567-42.pdf}: ASCII only, safe in every mail client and file system. */
    static String filename(TallyReportResponse r, ExportFormat format) {
        String container = r.containerNumber() == null ? "" : r.containerNumber().replaceAll("[^A-Za-z0-9-]", "");
        return "tally-" + (container.isEmpty() ? "" : container + "-") + r.id() + "." + format.extension();
    }
}
