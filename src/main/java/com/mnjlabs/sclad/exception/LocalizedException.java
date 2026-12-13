package com.mnjlabs.sclad.exception;

/**
 * Base for domain exceptions whose user-facing text comes from {@code messages_*.properties}.
 * {@link #getMessage()} stays English (for logs); the handler translates {@link #getCode()} per request locale.
 */
public abstract class LocalizedException extends RuntimeException {

    private final String code;
    private final transient Object[] args;

    protected LocalizedException(String code, String englishMessage, Object... args) {
        super(englishMessage);
        this.code = code;
        this.args = args;
    }

    public String getCode() {
        return code;
    }

    public Object[] getArgs() {
        return args.clone();
    }
}
