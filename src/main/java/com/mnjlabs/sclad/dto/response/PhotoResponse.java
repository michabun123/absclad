package com.mnjlabs.sclad.dto.response;

import java.time.Instant;

/** Photo metadata; the image itself is at {@code /api/v1/tally-reports/{reportId}/photos/{id}/image}. */
public record PhotoResponse(Long id, Integer lineNo, String caption, String contentType, int sizeBytes,
                            int width, int height, Instant createdAt, String createdBy) {
}
