package com.mnjlabs.sclad.mail;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;

/** Picks how e-mail leaves the app: MAIL_TRANSPORT=ses (Amazon SES API) or smtp (default). */
@Configuration
public class MailConfig {

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = "sclad.mail.transport", havingValue = "ses")
    SesV2Client sesClient(@Value("${sclad.mail.ses-region:us-east-1}") String region) {
        return SesV2Client.builder().region(Region.of(region)).build();
    }

    @Bean
    @ConditionalOnProperty(name = "sclad.mail.transport", havingValue = "ses")
    MailTransport sesMailTransport(SesV2Client ses) {
        return new SesMailTransport(ses);
    }

    @Bean
    @ConditionalOnProperty(name = "sclad.mail.transport", havingValue = "smtp", matchIfMissing = true)
    MailTransport smtpMailTransport(ObjectProvider<JavaMailSender> sender) {
        return new SmtpMailTransport(sender);
    }
}
