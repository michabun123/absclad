package com.mnjlabs.sclad.export;

/** Renders a {@link ReportDocument} to one file format. */
public interface ReportExporter {

    ExportFormat format();

    byte[] export(ReportDocument document);
}
