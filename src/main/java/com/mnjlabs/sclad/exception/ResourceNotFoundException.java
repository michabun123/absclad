package com.mnjlabs.sclad.exception;

public class ResourceNotFoundException extends LocalizedException {
    public ResourceNotFoundException(Long id) {
        super("error.report.notFound", "Tally report " + id + " not found", String.valueOf(id));
    }
}
