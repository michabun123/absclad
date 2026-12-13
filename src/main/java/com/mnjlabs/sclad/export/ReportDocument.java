package com.mnjlabs.sclad.export;

import java.util.List;

/**
 * Format-neutral, already-translated view of a tally report. Built once by {@link ReportDocumentBuilder}
 * and rendered by each {@link ReportExporter}, so PDF and Word always show the same content.
 *
 * @param rtl          true for Hebrew: tables run right-to-left
 * @param lineHeaders  line no, package type, marks, qty/load, count columns 1..n, total, pallets
 * @param lineRows     one row per line, same width as {@code lineHeaders}
 * @param totalsRow    same width as {@code lineHeaders}: label first, totals in the last two cells
 * @param photos       damage photos with a ready caption ("Line 2 · torn carton"); empty = no photo page
 */
public record ReportDocument(
        boolean rtl,
        String title,
        String subtitle,
        String status,
        String page,
        List<Field> header,
        List<String> lineHeaders,
        List<List<String>> lineRows,
        List<String> totalsRow,
        int countColumns,
        String remarksTitle,
        List<String> remarkHeaders,
        List<List<String>> remarkRows,
        String closingTitle,
        List<Field> closing,
        String footer,
        String photosTitle,
        List<Photo> photos
) {
    public record Field(String label, String value) {
    }

    /** An embedded image; {@code width}/{@code height} in pixels keep the aspect ratio when scaled to fit. */
    public record Photo(String caption, String contentType, byte[] data, int width, int height) {
        public boolean png() {
            return "image/png".equals(contentType);
        }
    }
}
