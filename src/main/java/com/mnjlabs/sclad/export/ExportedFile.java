package com.mnjlabs.sclad.export;

/** A rendered report ready to download or attach to an e-mail. */
public record ExportedFile(String filename, String contentType, byte[] content) {
}
