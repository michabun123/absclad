package com.mnjlabs.sclad.export;

import java.util.List;

/**
 * Format-neutral, already-translated view of a tally report. Built once by {@link ReportDocumentBuilder}
 * and rendered by each {@link ReportExporter}, so PDF and Word always show the same content.
 *
 * @param rtl          true for Hebrew: tables run right-to-left
 * @param company      company line of the paper form, may be empty
 * @param export       direction of the report: false = IMPORT, true = EXPORT
 * @param header       the 13 fields of the header box, in the order of the paper form
 * @param sheets       the package table cut into printed sheets of ten count columns (A4 portrait); the first
 *                     sheet also carries remarks and closing, the others continue the columns
 * @param closing      nine fields, three per row like the paper form
 * @param photos       damage photos with a ready caption ("Line 2 · torn carton"); empty = no photo page
 */
public record ReportDocument(
        boolean rtl,
        String title,
        String company,
        boolean export,
        String status,
        String page,
        List<Field> header,
        String packagesTitle,
        List<Sheet> sheets,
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

    /**
     * @param headers   line no, package type, marks, ten count columns, total, pallets
     * @param rows      same width as {@code headers}
     * @param totalsRow same width as {@code headers}: label first, totals in the last two cells
     */
    public record Sheet(List<String> headers, List<List<String>> rows, List<String> totalsRow) {
    }

    /** An embedded image; {@code width}/{@code height} in pixels keep the aspect ratio when scaled to fit. */
    public record Photo(String caption, String contentType, byte[] data, int width, int height) {
        public boolean png() {
            return "image/png".equals(contentType);
        }
    }
}
