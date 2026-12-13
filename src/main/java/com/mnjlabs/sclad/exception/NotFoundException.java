package com.mnjlabs.sclad.exception;

/** A directory entry (employee, job role, package type, photo) does not exist. */
public class NotFoundException extends LocalizedException {
    public NotFoundException(String code, Object id) {
        super(code, code + " " + id, String.valueOf(id));
    }
}
