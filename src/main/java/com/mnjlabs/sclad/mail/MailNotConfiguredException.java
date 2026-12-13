package com.mnjlabs.sclad.mail;

import com.mnjlabs.sclad.exception.LocalizedException;

/** No SMTP server is configured (SPRING_MAIL_HOST or MAIL_FROM missing): the UI falls back to the device's own share/mail app. */
public class MailNotConfiguredException extends LocalizedException {
    public MailNotConfiguredException() {
        super("error.mail.notConfigured", "E-mail sending is not configured");
    }
}
