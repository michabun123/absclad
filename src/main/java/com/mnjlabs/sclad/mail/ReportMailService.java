package com.mnjlabs.sclad.mail;

import com.mnjlabs.sclad.export.ExportFormat;
import com.mnjlabs.sclad.export.ExportedFile;
import com.mnjlabs.sclad.export.ReportExportService;
import com.mnjlabs.sclad.security.CurrentUser;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.Locale;
import java.util.Properties;

/**
 * Sends a report as an e-mail attachment. Optional: it is on only when {@code sclad.mail.from} (MAIL_FROM) is set and
 * the {@link MailTransport} is ready (Amazon SES API, or SMTP when SPRING_MAIL_HOST is set). When it is off,
 * {@link #enabled()} is false and the UI shares the file through the phone's own apps instead.
 */
@Service
public class ReportMailService {

    private static final Logger log = LoggerFactory.getLogger(ReportMailService.class);

    private final MailTransport transport;
    private final ReportExportService exports;
    private final MessageSource messages;
    private final CurrentUser currentUser;
    private final String from;
    private final String fromName;
    private final String replyTo;

    public ReportMailService(MailTransport transport, ReportExportService exports, MessageSource messages,
                             CurrentUser currentUser,
                             @Value("${sclad.mail.from:}") String from,
                             @Value("${sclad.mail.from-name:}") String fromName,
                             @Value("${sclad.mail.reply-to:}") String replyTo) {
        this.transport = transport;
        this.exports = exports;
        this.messages = messages;
        this.currentUser = currentUser;
        this.from = from.strip();
        this.fromName = fromName.strip();
        this.replyTo = replyTo.strip();
        log.info("E-mail: {} (transport {})", enabled() ? "on" : "off", transport.name());
    }

    public boolean enabled() {
        return transport.available() && !from.isBlank();
    }

    public void send(Long id, ReportEmailRequest request, Locale locale) {
        if (!enabled()) {
            throw new MailNotConfiguredException();
        }
        ExportedFile file = exports.export(id, ExportFormat.from(request.format()), locale);
        try {
            transport.send(build(file, request, locale));
            log.info("Tally report {} e-mailed to {} recipient(s) by {} via {}", id, request.to().size(),
                    currentUser.username(), transport.name());
        } catch (MessagingException | UnsupportedEncodingException | MailException e) {
            log.warn("E-mail of tally report {} failed: {}", id, e.getMessage());
            throw new MailSendFailedException(e);
        }
    }

    MimeMessage build(ExportedFile file, ReportEmailRequest request, Locale locale)
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mail = new MimeMessage(Session.getInstance(new Properties()));
        MimeMessageHelper helper = new MimeMessageHelper(mail, true, "UTF-8");
        if (fromName.isBlank()) {
            helper.setFrom(from);
        } else {
            helper.setFrom(from, fromName);
        }
        if (!replyTo.isBlank()) {
            helper.setReplyTo(replyTo);
        }
        helper.setTo(request.to().toArray(String[]::new));
        helper.setSubject(messages.getMessage("label.email.subject", new Object[]{file.filename()}, locale));
        String note = request.message() == null || request.message().isBlank() ? "" : request.message().trim() + "\n\n";
        helper.setText(note + messages.getMessage("label.email.body", new Object[]{currentUser.fullName()}, locale));
        helper.addAttachment(file.filename(), new ByteArrayResource(file.content()), file.contentType());
        return mail;
    }
}
