package com.mnjlabs.sclad.mail;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.MailException;

/**
 * Delivers a finished e-mail. Two implementations, chosen by {@code sclad.mail.transport} (MAIL_TRANSPORT):
 * {@link SmtpMailTransport} (default, any SMTP server) and {@link SesMailTransport} (Amazon SES API with the
 * ECS task role — no password to store).
 */
public interface MailTransport {

    /** False when this transport is not set up (then the UI shares files through the phone's apps). */
    boolean available();

    /** @throws MailException when the message cannot be delivered */
    void send(MimeMessage message);

    String name();
}
