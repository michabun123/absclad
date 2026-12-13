package com.mnjlabs.sclad.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailSendException;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.RawMessage;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Amazon SES v2 {@code SendEmail} with the complete MIME message (attachment included). Credentials come from the
 * default AWS chain — on ECS the task role — so there is no SMTP user or password to create, store or rotate.
 */
public class SesMailTransport implements MailTransport {

    private static final Logger log = LoggerFactory.getLogger(SesMailTransport.class);

    private final SesV2Client ses;

    public SesMailTransport(SesV2Client ses) {
        this.ses = ses;
    }

    @Override
    public boolean available() {
        return true;
    }

    @Override
    public void send(MimeMessage message) {
        try {
            ByteArrayOutputStream raw = new ByteArrayOutputStream();
            message.saveChanges();
            message.writeTo(raw);
            String id = ses.sendEmail(SendEmailRequest.builder()
                    .content(EmailContent.builder()
                            .raw(RawMessage.builder().data(SdkBytes.fromByteArray(raw.toByteArray())).build())
                            .build())
                    .build()).messageId();
            log.debug("SES accepted message {}", id);
        } catch (MessagingException | IOException e) {
            throw new MailSendException("Could not build the e-mail", e);
        } catch (SdkException e) {
            throw new MailSendException("Amazon SES refused the e-mail: " + e.getMessage(), e);
        }
    }

    @Override
    public String name() {
        return "ses";
    }
}
