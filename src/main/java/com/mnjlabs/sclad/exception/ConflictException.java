package com.mnjlabs.sclad.exception;

/** The change clashes with existing data: duplicate name, a package type still in use, … (HTTP 409). */
public class ConflictException extends LocalizedException {
    public ConflictException(String code, String englishMessage, Object... args) {
        super(code, englishMessage, args);
    }
}
