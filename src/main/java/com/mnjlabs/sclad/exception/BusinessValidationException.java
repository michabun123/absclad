package com.mnjlabs.sclad.exception;

/** A domain rule failed (e.g. end time before start time, missing closing data). */
public class BusinessValidationException extends LocalizedException {
    public BusinessValidationException(String code, String englishMessage, Object... args) {
        super(code, englishMessage, args);
    }
}
