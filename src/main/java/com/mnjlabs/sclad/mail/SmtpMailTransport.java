package com.mnjlabs.sclad.mail;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

/** SMTP through Spring's {@link JavaMailSender}; Spring Boot only creates one when SPRING_MAIL_HOST is set. */
public class SmtpMailTransport implements MailTransport {

    private final ObjectProvider<JavaMailSender> sender;

    public SmtpMailTransport(ObjectProvider<JavaMailSender> sender) {
        this.sender = sender;
    }

    @Override
    public boolean available() {
        return sender.getIfAvailable() != null;
    }

    @Override
    public void send(MimeMessage message) {
        JavaMailSender s = sender.getIfAvailable();
        if (s == null) {
            throw new MailSendException("SMTP is not configured (SPRING_MAIL_HOST)");
        }
        s.send(message);
    }

    @Override
    public String name() {
        return "smtp";
    }
}
