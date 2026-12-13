package com.mnjlabs.sclad.mail;

import com.mnjlabs.sclad.export.ExportFormat;
import com.mnjlabs.sclad.export.ExportedFile;
import com.mnjlabs.sclad.export.ReportExportService;
import com.mnjlabs.sclad.security.CurrentUser;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.mail.MailSendException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;
import software.amazon.awssdk.services.sesv2.model.SendEmailResponse;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Building the e-mail and handing it to the transport (SES API / SMTP), without any network. */
class ReportMailServiceTest {

    private final ReportExportService exports = mock(ReportExportService.class);
    private final CurrentUser user = mock(CurrentUser.class);
    private final StaticMessageSource messages = new StaticMessageSource();
    private final List<MimeMessage> sent = new ArrayList<>();
    private boolean transportReady = true;

    private final MailTransport fake = new MailTransport() {
        public boolean available() { return transportReady; }
        public void send(MimeMessage m) { sent.add(m); }
        public String name() { return "fake"; }
    };

    @BeforeEach
    void setUp() {
        messages.addMessage("label.email.subject", Locale.ENGLISH, "Tally report {0}");
        messages.addMessage("label.email.body", Locale.ENGLISH, "Sent by {0}.");
        when(user.fullName()).thenReturn("Yossi Levi");
        when(user.username()).thenReturn("yossi");
        when(exports.export(eq(7L), eq(ExportFormat.PDF), any()))
                .thenReturn(new ExportedFile("tally-MSKU1234567-7.pdf", "application/pdf", "%PDF-1.4 test".getBytes()));
    }

    private ReportMailService service(String from, String name, String replyTo) {
        return new ReportMailService(fake, exports, messages, user, from, name, replyTo);
    }

    @Test
    void sendsTheReportAsAnAttachmentFromTheConfiguredSender() throws Exception {
        service("tally@sclad.mnjlabs.com", "דוח טאלי", "office@example.com")
                .send(7L, new ReportEmailRequest(List.of("secretary@example.com", "boss@example.com"), "Please file", "pdf"),
                        Locale.ENGLISH);

        assertThat(sent).hasSize(1);
        MimeMessage m = sent.get(0);
        InternetAddress from = (InternetAddress) m.getFrom()[0];
        assertThat(from.getAddress()).isEqualTo("tally@sclad.mnjlabs.com");
        assertThat(from.getPersonal()).isEqualTo("דוח טאלי");
        assertThat(Arrays.stream(m.getRecipients(Message.RecipientType.TO)).map(Address::toString))
                .containsExactly("secretary@example.com", "boss@example.com");
        assertThat(m.getReplyTo()[0].toString()).isEqualTo("office@example.com");
        assertThat(m.getSubject()).isEqualTo("Tally report tally-MSKU1234567-7.pdf");
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        m.writeTo(raw);
        String mime = raw.toString(StandardCharsets.UTF_8);
        assertThat(mime).contains("filename=tally-MSKU1234567-7.pdf").contains("Please file").contains("Sent by Yossi Levi.");
    }

    @Test
    void isOffWithoutSenderOrTransport() {
        assertThat(service("", "", "").enabled()).isFalse();
        transportReady = false;
        assertThat(service("tally@sclad.mnjlabs.com", "", "").enabled()).isFalse();
        assertThatThrownBy(() -> service("tally@sclad.mnjlabs.com", "", "")
                .send(7L, new ReportEmailRequest(List.of("a@example.com"), null, "pdf"), Locale.ENGLISH))
                .isInstanceOf(MailNotConfiguredException.class);
    }

    @Test
    void sesTransportSendsTheRawMessage() throws Exception {
        SesV2Client ses = mock(SesV2Client.class);
        when(ses.sendEmail(any(SendEmailRequest.class))).thenReturn(SendEmailResponse.builder().messageId("m-1").build());
        ReportMailService svc = new ReportMailService(new SesMailTransport(ses), exports, messages, user,
                "tally@sclad.mnjlabs.com", "Tally Report", "");
        svc.send(7L, new ReportEmailRequest(List.of("secretary@example.com"), null, "pdf"), Locale.ENGLISH);

        var captor = org.mockito.ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(ses).sendEmail(captor.capture());
        String raw = captor.getValue().content().raw().data().asUtf8String();
        assertThat(raw).contains("To: secretary@example.com").contains("Tally Report <tally@sclad.mnjlabs.com>")
                .contains("application/pdf");
    }

    @Test
    void sesErrorBecomesMailSendFailed() throws Exception {
        SesV2Client ses = mock(SesV2Client.class);
        when(ses.sendEmail(any(SendEmailRequest.class))).thenThrow(SdkClientException.create("no credentials"));
        MimeMessage plain = new MimeMessage((jakarta.mail.Session) null);
        plain.setText("hello");
        assertThatThrownBy(() -> new SesMailTransport(ses).send(plain))
                .isInstanceOf(MailSendException.class).hasMessageContaining("no credentials");
        ReportMailService svc = new ReportMailService(new SesMailTransport(ses), exports, messages, user,
                "tally@sclad.mnjlabs.com", "", "");
        assertThatThrownBy(() -> svc.send(7L, new ReportEmailRequest(List.of("a@example.com"), null, "pdf"), Locale.ENGLISH))
                .isInstanceOf(MailSendFailedException.class);
    }
}
