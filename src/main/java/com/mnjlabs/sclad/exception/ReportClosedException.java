package com.mnjlabs.sclad.exception;

/** Thrown when a CLOSED tally report is modified or deleted. */
public class ReportClosedException extends LocalizedException {
    public ReportClosedException(Long id) {
        super("error.report.closed", "Tally report " + id + " is closed and can no longer be changed", String.valueOf(id));
    }
}
