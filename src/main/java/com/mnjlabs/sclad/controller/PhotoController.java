package com.mnjlabs.sclad.controller;

import com.mnjlabs.sclad.dto.response.PhotoResponse;
import com.mnjlabs.sclad.service.PhotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;

/** Damage photos ("תמונות נזק") of a report — taken with the phone camera, included in PDF and Word. */
@RestController
@RequestMapping("/api/v1/tally-reports/{reportId}/photos")
@Tag(name = "Damage photos")
public class PhotoController {

    private final PhotoService photos;

    public PhotoController(PhotoService photos) {
        this.photos = photos;
    }

    @GetMapping
    public List<PhotoResponse> list(@PathVariable Long reportId) {
        return photos.list(reportId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a JPEG/PNG photo, optionally for a remarks line number, with a caption")
    public ResponseEntity<PhotoResponse> upload(@PathVariable Long reportId, @RequestPart("file") MultipartFile file,
                                                @RequestParam(required = false) Integer lineNo,
                                                @RequestParam(required = false) String caption) throws IOException {
        PhotoResponse saved = photos.upload(reportId, file.getBytes(), lineNo, caption);
        return ResponseEntity.created(URI.create("/api/v1/tally-reports/" + reportId + "/photos/" + saved.id() + "/image"))
                .body(saved);
    }

    @GetMapping("/{photoId}/image")
    public ResponseEntity<byte[]> image(@PathVariable Long reportId, @PathVariable Long photoId) {
        PhotoService.Image img = photos.image(reportId, photoId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(img.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())   // a photo never changes
                .body(img.data());
    }

    @DeleteMapping("/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long reportId, @PathVariable Long photoId) {
        photos.delete(reportId, photoId);
    }
}
