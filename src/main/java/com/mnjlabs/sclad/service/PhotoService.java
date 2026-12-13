package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.config.TallyProperties;
import com.mnjlabs.sclad.domain.TallyPhoto;
import com.mnjlabs.sclad.domain.TallyReport;
import com.mnjlabs.sclad.dto.response.PhotoResponse;
import com.mnjlabs.sclad.exception.BusinessValidationException;
import com.mnjlabs.sclad.exception.NotFoundException;
import com.mnjlabs.sclad.exception.ReportClosedException;
import com.mnjlabs.sclad.exception.ResourceNotFoundException;
import com.mnjlabs.sclad.repository.TallyPhotoRepository;
import com.mnjlabs.sclad.repository.TallyReportRepository;
import com.mnjlabs.sclad.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Damage photos of a report. The phone already shrinks a photo to about 1600 px / 300 KB before upload; the server
 * still checks that the file really is a JPEG or PNG image and scales down anything larger than {@value #MAX_SIDE} px.
 * Like the rest of the report, photos are locked once the report is closed.
 */
@Service
@Transactional(readOnly = true)
public class PhotoService {

    private static final Logger log = LoggerFactory.getLogger(PhotoService.class);
    static final int MAX_SIDE = 2560;
    static final int MAX_BYTES = 8 * 1024 * 1024;
    static final String NOT_FOUND = "error.photo.notFound";

    /** A stored image, ready to send or to embed in an export. */
    public record Image(Long id, Integer lineNo, String caption, String contentType, byte[] data, int width, int height) {
    }

    private final TallyPhotoRepository photos;
    private final TallyReportRepository reports;
    private final CurrentUser currentUser;
    private final TallyProperties props;

    public PhotoService(TallyPhotoRepository photos, TallyReportRepository reports, CurrentUser currentUser,
                        TallyProperties props) {
        this.photos = photos;
        this.reports = reports;
        this.currentUser = currentUser;
        this.props = props;
    }

    public List<PhotoResponse> list(Long reportId) {
        findReport(reportId);
        return photos.listByReport(reportId);
    }

    public Image image(Long reportId, Long photoId) {
        TallyPhoto p = photos.findByIdAndReportId(photoId, reportId)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND, photoId));
        return toImage(p);
    }

    /** All photos with their bytes, in line order — for PDF / Word. */
    public List<Image> forExport(Long reportId) {
        return photos.findWithDataByReport(reportId).stream().map(PhotoService::toImage).toList();
    }

    @Transactional
    public PhotoResponse upload(Long reportId, byte[] content, Integer lineNo, String caption) {
        TallyReport report = findReport(reportId);
        if (report.isClosed()) {
            throw new ReportClosedException(reportId);
        }
        if (photos.countByReportId(reportId) >= props.maxPhotos()) {
            throw new BusinessValidationException("error.photo.tooMany", "Too many photos",
                    String.valueOf(props.maxPhotos()));
        }
        if (lineNo != null && (lineNo < 1 || lineNo > 999)) {
            throw new BusinessValidationException("error.photo.lineNo", "Line number out of range");
        }
        Decoded img = decode(content);

        TallyPhoto p = new TallyPhoto();
        p.setReport(report);
        p.setLineNo(lineNo);
        p.setCaption(caption == null || caption.isBlank() ? null : caption.strip().substring(0, Math.min(200, caption.strip().length())));
        p.setContentType(img.contentType());
        p.setImage(img.data(), img.width(), img.height());
        p.setCreatedBy(currentUser.username());
        TallyPhoto saved = photos.save(p);
        log.info("Photo {} added to report {} (line {}, {}x{}, {} bytes) by {}", saved.getId(), reportId, lineNo,
                img.width(), img.height(), img.data().length, currentUser.username());
        return new PhotoResponse(saved.getId(), saved.getLineNo(), saved.getCaption(), saved.getContentType(),
                saved.getSizeBytes(), saved.getWidth(), saved.getHeight(), saved.getCreatedAt(), saved.getCreatedBy());
    }

    @Transactional
    public void delete(Long reportId, Long photoId) {
        if (findReport(reportId).isClosed()) {
            throw new ReportClosedException(reportId);
        }
        TallyPhoto p = photos.findByIdAndReportId(photoId, reportId)
                .orElseThrow(() -> new NotFoundException(NOT_FOUND, photoId));
        photos.delete(p);
        log.info("Photo {} of report {} deleted by {}", photoId, reportId, currentUser.username());
    }

    private TallyReport findReport(Long id) {
        return reports.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    private static Image toImage(TallyPhoto p) {
        return new Image(p.getId(), p.getLineNo(), p.getCaption(), p.getContentType(), p.getData(), p.getWidth(), p.getHeight());
    }

    // ------------------------------------------------------------------ image checks

    record Decoded(String contentType, byte[] data, int width, int height) {
    }

    /** Accepts JPEG and PNG only (what PDF and Word can embed), checked by content — not by the file name. */
    static Decoded decode(byte[] content) {
        if (content == null || content.length == 0) {
            throw new BusinessValidationException("error.photo.empty", "Empty file");
        }
        if (content.length > MAX_BYTES) {
            throw new BusinessValidationException("error.photo.tooLarge", "Photo too large", String.valueOf(MAX_BYTES / 1024 / 1024));
        }
        String type = sniff(content);
        if (type == null) {
            throw new BusinessValidationException("error.photo.type", "Only JPEG or PNG photos");
        }
        BufferedImage image;
        try {
            image = ImageIO.read(new ByteArrayInputStream(content));
        } catch (IOException | RuntimeException e) {
            image = null;
        }
        if (image == null) {
            throw new BusinessValidationException("error.photo.type", "Unreadable image");
        }
        int w = image.getWidth(), h = image.getHeight();
        if (Math.max(w, h) <= MAX_SIDE) {
            return new Decoded(type, content, w, h);
        }
        double scale = (double) MAX_SIDE / Math.max(w, h);
        int nw = Math.max(1, (int) Math.round(w * scale)), nh = Math.max(1, (int) Math.round(h * scale));
        BufferedImage scaled = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(image, 0, 0, nw, nh, java.awt.Color.WHITE, null);
        } finally {
            g.dispose();
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(scaled, "jpg", out);
            return new Decoded("image/jpeg", out.toByteArray(), nw, nh);
        } catch (IOException e) {
            throw new IllegalStateException("Could not re-encode photo", e);
        }
    }

    static String sniff(byte[] b) {
        if (b.length > 3 && (b[0] & 0xff) == 0xFF && (b[1] & 0xff) == 0xD8 && (b[2] & 0xff) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length > 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        return null;
    }
}
