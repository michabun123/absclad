package com.mnjlabs.sclad.export;

import com.mnjlabs.sclad.exception.BusinessValidationException;

import java.util.Locale;

/** File formats a tally report can be exported to. */
public enum ExportFormat {
    PDF("application/pdf", "pdf"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx");

    private final String contentType;
    private final String extension;

    ExportFormat(String contentType, String extension) {
        this.contentType = contentType;
        this.extension = extension;
    }

    public String contentType() {
        return contentType;
    }

    public String extension() {
        return extension;
    }

    /** Case-insensitive parse ("pdf", "DOCX"); unknown values are a 422 with a translated message. */
    public static ExportFormat from(String value) {
        if (value == null || value.isBlank()) {
            return PDF;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessValidationException("error.export.format", "Unknown export format: " + value, value);
        }
    }
}
