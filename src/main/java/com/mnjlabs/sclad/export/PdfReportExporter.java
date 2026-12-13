package com.mnjlabs.sclad.export;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * A4 landscape PDF that mirrors the paper TALLY REPORT. Hebrew runs right-to-left through
 * {@link PdfWriter#RUN_DIRECTION_RTL}; English and Russian use LTR with bidi so Hebrew values still read correctly.
 * DejaVu Sans (from the jasperreports-fonts jar) covers Hebrew, Cyrillic and Latin and is embedded.
 */
@Component
public class PdfReportExporter implements ReportExporter {

    private static final Logger log = LoggerFactory.getLogger(PdfReportExporter.class);
    private static final String FONT_DIR = "/net/sf/jasperreports/fonts/dejavu/";

    private static final Color PRIMARY = new Color(0x08, 0x42, 0xa0);
    private static final Color HEAD_BG = new Color(0xe3, 0xeb, 0xfa);
    private static final Color LABEL_BG = new Color(0xf1, 0xf4, 0xfa);
    private static final Color TOTAL_BG = new Color(0xd3, 0xe3, 0xfd);
    private static final Color GRID = new Color(0xb8, 0xc0, 0xcc);
    private static final Color MUTED = new Color(0x5f, 0x63, 0x68);
    private static final float PHOTO_W = 250;
    private static final float PHOTO_H = 180;

    private final BaseFont regular;
    private final BaseFont bold;

    public PdfReportExporter() {
        this.regular = loadFont("DejaVuSans.ttf");
        this.bold = loadFont("DejaVuSans-Bold.ttf");
    }

    @Override
    public ExportFormat format() {
        return ExportFormat.PDF;
    }

    @Override
    public byte[] export(ReportDocument d) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document pdf = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
        try {
            PdfWriter writer = PdfWriter.getInstance(pdf, out);
            writer.setRunDirection(dir(d));
            pdf.addTitle(d.title() + " " + d.status());
            pdf.addCreator("sclad");
            pdf.open();
            pdf.add(titleBar(d));
            pdf.add(fieldGrid(d, d.header(), 4));
            pdf.add(linesTable(d));
            pdf.add(sectionTitle(d, d.remarksTitle()));
            pdf.add(remarksTable(d));
            pdf.add(sectionTitle(d, d.closingTitle()));
            pdf.add(fieldGrid(d, d.closing(), 5));
            pdf.add(footer(d));
            if (!d.photos().isEmpty()) {
                pdf.newPage();
                pdf.add(sectionTitle(d, d.photosTitle() + " (" + d.photos().size() + ")"));
                pdf.add(photoGrid(d));
            }
            pdf.close();
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("PDF export failed", e);
        }
        return out.toByteArray();
    }

    // ------------------------------------------------------------------ blocks

    private PdfPTable titleBar(ReportDocument d) {
        PdfPTable t = table(d, new float[]{5, 2, 2});
        PdfPCell title = cell(d, d.title(), new Font(bold, 18, Font.NORMAL, Color.WHITE), PRIMARY);
        title.setPaddingBottom(2);
        t.addCell(title);
        t.addCell(cell(d, d.status(), new Font(bold, 10, Font.NORMAL, Color.WHITE), PRIMARY));
        t.addCell(cell(d, d.page(), new Font(regular, 10, Font.NORMAL, Color.WHITE), PRIMARY));
        PdfPCell sub = cell(d, d.subtitle(), new Font(regular, 9, Font.NORMAL, new Color(0xd3, 0xe3, 0xfd)), PRIMARY);
        sub.setColspan(3);
        sub.setPaddingTop(0);
        sub.setPaddingBottom(6);
        t.addCell(sub);
        t.setSpacingAfter(8);
        return t;
    }

    private PdfPTable fieldGrid(ReportDocument d, List<ReportDocument.Field> fields, int perRow) {
        float[] widths = new float[perRow * 2];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = i % 2 == 0 ? 1.1f : 1.9f;
        }
        PdfPTable t = table(d, widths);
        Font label = new Font(regular, 8, Font.NORMAL, MUTED);
        Font value = new Font(bold, 9.5f);
        for (ReportDocument.Field f : fields) {
            t.addCell(bordered(cell(d, f.label(), label, LABEL_BG)));
            t.addCell(bordered(cell(d, f.value(), value, null)));
        }
        int rest = (perRow - fields.size() % perRow) % perRow;
        for (int i = 0; i < rest * 2; i++) {
            t.addCell(bordered(cell(d, "", value, null)));
        }
        t.setSpacingAfter(8);
        return t;
    }

    private PdfPTable linesTable(ReportDocument d) {
        int n = d.countColumns();
        float countWidth = n <= 12 ? 3.2f : Math.max(1.6f, 38f / n);
        float[] widths = new float[4 + n + 2];
        widths[0] = 3;
        widths[1] = 5;
        widths[2] = 13;
        widths[3] = 4.5f;
        for (int i = 0; i < n; i++) {
            widths[4 + i] = countWidth;
        }
        widths[4 + n] = 5;
        widths[5 + n] = 7;
        PdfPTable t = table(d, widths);
        float size = n <= 12 ? 9 : 7.5f;
        Font head = new Font(bold, size - 0.5f);
        Font body = new Font(regular, size);
        Font strong = new Font(bold, size);

        for (String h : d.lineHeaders()) {
            PdfPCell c = bordered(cell(d, h, head, HEAD_BG));
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(c);
        }
        t.setHeaderRows(1);
        for (List<String> row : d.lineRows()) {
            for (int i = 0; i < row.size(); i++) {
                boolean total = i == row.size() - 2;
                PdfPCell c = bordered(cell(d, row.get(i), total ? strong : body, total || i == 0 ? LABEL_BG : null));
                c.setMinimumHeight(15);
                if (i != 2) {
                    c.setHorizontalAlignment(Element.ALIGN_CENTER);
                }
                t.addCell(c);
            }
        }
        List<String> totals = d.totalsRow();
        PdfPCell label = bordered(cell(d, totals.get(0), strong, TOTAL_BG));
        label.setColspan(totals.size() - 2);
        t.addCell(label);
        for (int i = totals.size() - 2; i < totals.size(); i++) {
            PdfPCell c = bordered(cell(d, totals.get(i), new Font(bold, size + 1), TOTAL_BG));
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(c);
        }
        t.setSpacingAfter(6);
        return t;
    }

    private PdfPTable remarksTable(ReportDocument d) {
        PdfPTable t = table(d, new float[]{1, 8, 8});
        Font head = new Font(bold, 8.5f);
        Font body = new Font(regular, 9);
        d.remarkHeaders().forEach(h -> t.addCell(bordered(cell(d, h, head, HEAD_BG))));
        for (List<String> row : d.remarkRows()) {
            for (int i = 0; i < row.size(); i++) {
                PdfPCell c = bordered(cell(d, row.get(i), body, i == 0 ? LABEL_BG : null));
                c.setMinimumHeight(16);
                if (i == 0) {
                    c.setHorizontalAlignment(Element.ALIGN_CENTER);
                }
                t.addCell(c);
            }
        }
        t.setSpacingAfter(6);
        return t;
    }

    /** Three photos per row, each scaled to fit its cell, caption underneath. */
    private PdfPTable photoGrid(ReportDocument d) throws IOException {
        PdfPTable t = table(d, new float[]{1, 1, 1});
        Font captionFont = new Font(regular, 8.5f, Font.NORMAL, MUTED);
        for (ReportDocument.Photo photo : d.photos()) {
            Image img = Image.getInstance(photo.data());
            img.scaleToFit(PHOTO_W, PHOTO_H);
            img.setAlignment(Image.MIDDLE);
            PdfPCell c = new PdfPCell();
            c.setRunDirection(dir(d));
            c.setBorder(Rectangle.BOX);
            c.setBorderColor(GRID);
            c.setBorderWidth(0.5f);
            c.setPadding(5);
            c.setFixedHeight(PHOTO_H + 34);
            c.addElement(img);
            Paragraph caption = new Paragraph(photo.caption(), captionFont);
            caption.setAlignment(Element.ALIGN_CENTER);
            caption.setSpacingBefore(3);
            c.addElement(caption);
            t.addCell(c);
        }
        int rest = (3 - d.photos().size() % 3) % 3;
        for (int i = 0; i < rest; i++) {
            PdfPCell empty = new PdfPCell();
            empty.setBorder(Rectangle.NO_BORDER);
            t.addCell(empty);
        }
        return t;
    }

    private PdfPTable sectionTitle(ReportDocument d, String text) {
        PdfPTable t = table(d, new float[]{1});
        PdfPCell c = cell(d, text, new Font(bold, 11, Font.NORMAL, PRIMARY), null);
        c.setPaddingTop(6);
        c.setPaddingBottom(2);
        t.addCell(c);
        return t;
    }

    private PdfPTable footer(ReportDocument d) {
        PdfPTable t = table(d, new float[]{1});
        t.addCell(cell(d, d.footer(), new Font(regular, 7.5f, Font.NORMAL, MUTED), null));
        t.setSpacingBefore(4);
        return t;
    }

    // ------------------------------------------------------------------ helpers

    private static int dir(ReportDocument d) {
        return d.rtl() ? PdfWriter.RUN_DIRECTION_RTL : PdfWriter.RUN_DIRECTION_LTR;
    }

    /** Widths are given in reading order; OpenPDF lays them out left-to-right even for RTL tables, so mirror them. */
    private static PdfPTable table(ReportDocument d, float[] widths) {
        float[] w = widths.clone();
        if (d.rtl()) {
            for (int i = 0, j = w.length - 1; i < j; i++, j--) {
                float tmp = w[i];
                w[i] = w[j];
                w[j] = tmp;
            }
        }
        PdfPTable t = new PdfPTable(w);
        t.setWidthPercentage(100);
        t.setRunDirection(dir(d));
        t.setSplitLate(false);
        return t;
    }

    private static PdfPCell cell(ReportDocument d, String text, Font font, Color background) {
        PdfPCell c = new PdfPCell(new Phrase(text == null ? "" : text, font));
        c.setRunDirection(dir(d));
        if (d.rtl() && text != null && !text.isEmpty() && !hasRtlLetters(text)) {
            // Latin-only values (40' HC, S-448812, MSKU…) keep their own order inside a Hebrew table
            c.setRunDirection(PdfWriter.RUN_DIRECTION_LTR);
            c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        }
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(3);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (background != null) {
            c.setBackgroundColor(background);
        }
        return c;
    }

    static boolean hasRtlLetters(String text) {
        return text.codePoints().anyMatch(cp -> {
            Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
            return block == Character.UnicodeBlock.HEBREW || block == Character.UnicodeBlock.ARABIC;
        });
    }

    private static PdfPCell bordered(PdfPCell c) {
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(GRID);
        c.setBorderWidth(0.5f);
        return c;
    }

    private static BaseFont loadFont(String file) {
        try (InputStream in = PdfReportExporter.class.getResourceAsStream(FONT_DIR + file)) {
            if (in == null) {
                throw new IllegalStateException("Font not on classpath: " + FONT_DIR + file);
            }
            BaseFont font = BaseFont.createFont(file, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, in.readAllBytes(), null);
            log.debug("Loaded PDF font {}", file);
            return font;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
