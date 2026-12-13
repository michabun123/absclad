package com.mnjlabs.sclad.mail;

import com.mnjlabs.sclad.exception.LocalizedException;

/** The SMTP server refused or could not be reached. */
public class MailSendFailedException extends LocalizedException {
    public MailSendFailedException(Throwable cause) {
        super("error.mail.failed", "Sending the e-mail failed");
        initCause(cause);
    }
}
