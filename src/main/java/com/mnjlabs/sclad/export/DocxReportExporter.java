package com.mnjlabs.sclad.export;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableRowAlign;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.List;

/**
 * Editable Word (.docx) version of the report, A4 landscape. For Hebrew, paragraphs and tables are marked
 * right-to-left (w:bidi / w:bidiVisual / w:rtl) and sizes are also set for complex scripts (w:szCs / w:bCs),
 * otherwise Word ignores them for Hebrew text.
 */
@Component
public class DocxReportExporter implements ReportExporter {

    private static final String FONT = "Arial";
    private static final String PRIMARY = "0842A0";
    private static final String HEAD_BG = "E3EBFA";
    private static final String LABEL_BG = "F1F4FA";
    private static final String TOTAL_BG = "D3E3FD";
    private static final String MUTED = "5F6368";
    private static final double PHOTO_W = 215;   // points
    private static final double PHOTO_H = 155;

    @Override
    public ExportFormat format() {
        return ExportFormat.DOCX;
    }

    @Override
    public byte[] export(ReportDocument d) {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            pageSetup(doc, d.rtl());

            XWPFParagraph title = paragraph(doc, d);
            run(title, d, d.title(), 22, true, PRIMARY);
            run(title, d, "    " + d.status() + "  ·  " + d.page(), 11, false, MUTED);
            run(paragraph(doc, d), d, d.subtitle(), 9, false, MUTED);

            fieldGrid(doc, d, d.header(), 4);
            spacer(doc, d);
            linesTable(doc, d);
            heading(doc, d, d.remarksTitle());
            remarksTable(doc, d);
            heading(doc, d, d.closingTitle());
            fieldGrid(doc, d, d.closing(), 5);
            run(paragraph(doc, d), d, d.footer(), 8, false, MUTED);
            if (!d.photos().isEmpty()) {
                XWPFParagraph h = paragraph(doc, d);
                h.setPageBreak(true);
                run(h, d, d.photosTitle() + " (" + d.photos().size() + ")", 12, true, PRIMARY);
                photoGrid(doc, d);
            }

            doc.write(out);
            return out.toByteArray();
        } catch (IOException | InvalidFormatException e) {
            throw new IllegalStateException("DOCX export failed", e);
        }
    }

    /** Three photos per row (about 7.6 × 5.5 cm each), caption underneath. */
    private void photoGrid(XWPFDocument doc, ReportDocument d) throws IOException, InvalidFormatException {
        List<ReportDocument.Photo> photos = d.photos();
        int rows = (photos.size() + 2) / 3;
        XWPFTable t = table(doc, d, rows, 3);
        for (int i = 0; i < photos.size(); i++) {
            ReportDocument.Photo photo = photos.get(i);
            XWPFTableCell cell = t.getRow(i / 3).getCell(i % 3);
            XWPFParagraph p = cell.getParagraphs().get(0);
            p.setAlignment(ParagraphAlignment.CENTER);
            p.setSpacingAfter(40);
            double scale = Math.min(PHOTO_W / photo.width(), PHOTO_H / photo.height());
            p.createRun().addPicture(new ByteArrayInputStream(photo.data()),
                    photo.png() ? Document.PICTURE_TYPE_PNG : Document.PICTURE_TYPE_JPEG, "photo-" + (i + 1),
                    Units.toEMU(photo.width() * scale), Units.toEMU(photo.height() * scale));
            XWPFParagraph caption = cell.addParagraph();
            caption.setAlignment(ParagraphAlignment.CENTER);
            caption.setSpacingAfter(0);
            bidi(caption, d);
            run(caption, d, photo.caption(), 8, false, MUTED);
        }
        widths(t, 3, i -> 1.0);
    }

    // ------------------------------------------------------------------ blocks

    private void fieldGrid(XWPFDocument doc, ReportDocument d, List<ReportDocument.Field> fields, int perRow) {
        int rows = (fields.size() + perRow - 1) / perRow;
        XWPFTable t = table(doc, d, rows, perRow * 2);
        for (int i = 0; i < fields.size(); i++) {
            XWPFTableRow row = t.getRow(i / perRow);
            int col = (i % perRow) * 2;
            text(row.getCell(col), d, fields.get(i).label(), 8, false, MUTED, LABEL_BG);
            text(row.getCell(col + 1), d, fields.get(i).value(), 10, true, null, null);
        }
        widths(t, perRow * 2, i -> i % 2 == 0 ? 1.1 : 1.9);
    }

    private void linesTable(XWPFDocument doc, ReportDocument d) {
        int cols = d.lineHeaders().size();
        int n = d.countColumns();
        XWPFTable t = table(doc, d, d.lineRows().size() + 2, cols);
        int size = n <= 12 ? 9 : 7;
        for (int c = 0; c < cols; c++) {
            text(t.getRow(0).getCell(c), d, d.lineHeaders().get(c), size, true, null, HEAD_BG).setAlignment(ParagraphAlignment.CENTER);
        }
        t.getRow(0).setRepeatHeader(true);
        for (int r = 0; r < d.lineRows().size(); r++) {
            List<String> row = d.lineRows().get(r);
            for (int c = 0; c < cols; c++) {
                boolean total = c == cols - 2;
                XWPFParagraph p = text(t.getRow(r + 1).getCell(c), d, row.get(c), size, total, null,
                        total || c == 0 ? LABEL_BG : null);
                if (c != 2) {
                    p.setAlignment(ParagraphAlignment.CENTER);
                }
            }
        }
        XWPFTableRow totals = t.getRow(d.lineRows().size() + 1);
        for (int c = 0; c < cols; c++) {
            XWPFParagraph p = text(totals.getCell(c), d, d.totalsRow().get(c), size + 1, true, null, TOTAL_BG);
            if (c >= cols - 2) {
                p.setAlignment(ParagraphAlignment.CENTER);
            }
        }
        double countWidth = n <= 12 ? 3.2 : Math.max(1.6, 38.0 / n);
        widths(t, cols, i -> switch (i < 4 ? i : (i >= cols - 2 ? i - cols : 99)) {
            case 0 -> 3.0;
            case 1 -> 5.0;
            case 2 -> 13.0;
            case 3 -> 4.5;
            case -2 -> 5.0;
            case -1 -> 7.0;
            default -> countWidth;
        });
    }

    private void remarksTable(XWPFDocument doc, ReportDocument d) {
        XWPFTable t = table(doc, d, d.remarkRows().size() + 1, 3);
        for (int c = 0; c < 3; c++) {
            text(t.getRow(0).getCell(c), d, d.remarkHeaders().get(c), 9, true, null, HEAD_BG);
        }
        for (int r = 0; r < d.remarkRows().size(); r++) {
            for (int c = 0; c < 3; c++) {
                text(t.getRow(r + 1).getCell(c), d, d.remarkRows().get(r).get(c), 9, false, null, c == 0 ? LABEL_BG : null);
            }
        }
        widths(t, 3, i -> i == 0 ? 1.0 : 8.0);
    }

    private void heading(XWPFDocument doc, ReportDocument d, String text) {
        XWPFParagraph p = paragraph(doc, d);
        p.setSpacingBefore(200);
        run(p, d, text, 12, true, PRIMARY);
    }

    private void spacer(XWPFDocument doc, ReportDocument d) {
        paragraph(doc, d).setSpacingAfter(0);
    }

    // ------------------------------------------------------------------ helpers

    private static void pageSetup(XWPFDocument doc, boolean rtl) {
        CTSectPr sect = doc.getDocument().getBody().isSetSectPr()
                ? doc.getDocument().getBody().getSectPr() : doc.getDocument().getBody().addNewSectPr();
        CTPageSz size = sect.isSetPgSz() ? sect.getPgSz() : sect.addNewPgSz();
        size.setOrient(STPageOrientation.LANDSCAPE);
        size.setW(BigInteger.valueOf(16838));
        size.setH(BigInteger.valueOf(11906));
        CTPageMar margin = sect.isSetPgMar() ? sect.getPgMar() : sect.addNewPgMar();
        BigInteger m = BigInteger.valueOf(567);   // 1 cm
        margin.setTop(m);
        margin.setBottom(m);
        margin.setLeft(m);
        margin.setRight(m);
        if (rtl && !sect.isSetBidi()) {
            sect.addNewBidi();
        }
    }

    private static XWPFParagraph paragraph(XWPFDocument doc, ReportDocument d) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        bidi(p, d);
        return p;
    }

    private static void bidi(XWPFParagraph p, ReportDocument d) {
        if (d.rtl()) {
            CTPPr ppr = p.getCTP().isSetPPr() ? p.getCTP().getPPr() : p.getCTP().addNewPPr();
            if (!ppr.isSetBidi()) {
                ppr.addNewBidi();
            }
        }
    }

    private static XWPFRun run(XWPFParagraph p, ReportDocument d, String text, int size, boolean bold, String color) {
        XWPFRun r = p.createRun();
        r.setText(text == null ? "" : text);
        r.setFontFamily(FONT);
        r.setFontFamily(FONT, XWPFRun.FontCharRange.cs);
        r.setFontSize(size);
        r.setBold(bold);
        if (color != null) {
            r.setColor(color);
        }
        CTR ctr = r.getCTR();
        CTRPr rpr = ctr.isSetRPr() ? ctr.getRPr() : ctr.addNewRPr();
        rpr.addNewSzCs().setVal(BigInteger.valueOf(size * 2L));
        if (bold) {
            rpr.addNewBCs();
        }
        if (d.rtl()) {
            rpr.addNewRtl();
        }
        return r;
    }

    private static XWPFTable table(XWPFDocument doc, ReportDocument d, int rows, int cols) {
        XWPFTable t = doc.createTable(rows, cols);
        t.setWidth("100%");
        t.setTableAlignment(TableRowAlign.CENTER);
        t.setCellMargins(30, 60, 30, 60);
        String grid = "B8C0CC";
        t.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        t.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        t.setTopBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        t.setBottomBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        t.setLeftBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        t.setRightBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, grid);
        if (d.rtl()) {
            CTTblPr pr = t.getCTTbl().getTblPr() != null ? t.getCTTbl().getTblPr() : t.getCTTbl().addNewTblPr();
            if (!pr.isSetBidiVisual()) {
                pr.addNewBidiVisual();
            }
        }
        return t;
    }

    private static XWPFParagraph text(XWPFTableCell cell, ReportDocument d, String text, int size, boolean bold,
                                      String color, String background) {
        XWPFParagraph p = cell.getParagraphs().get(0);
        p.setSpacingAfter(0);
        bidi(p, d);
        run(p, d, text, size, bold, color);
        if (background != null) {
            cell.setColor(background);
        }
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
        return p;
    }

    /** Relative column weights → percentage widths on every cell (Word honours per-cell widths). */
    private static void widths(XWPFTable t, int cols, java.util.function.IntToDoubleFunction weight) {
        double sum = 0;
        for (int i = 0; i < cols; i++) {
            sum += weight.applyAsDouble(i);
        }
        for (XWPFTableRow row : t.getRows()) {
            for (int i = 0; i < cols && i < row.getTableCells().size(); i++) {
                row.getCell(i).setWidth(String.format(java.util.Locale.ROOT, "%.2f%%", 100 * weight.applyAsDouble(i) / sum));
            }
        }
    }
}
