package com.hrm.saas.common.mail.provider.impl;

import com.hrm.saas.common.mail.dto.EmailMessage;
import com.hrm.saas.common.mail.provider.EmailProvider;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "smtp", matchIfMissing = true)
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.from:noreply@hrmsaas.com}")
    private String fromEmail;

    @Override
    public void sendEmail(EmailMessage email) {
        Context context = new Context();
        if (email.getVariables() != null) {
            context.setVariables(email.getVariables());
        }
        String htmlBody = templateEngine.process(email.getTemplateName(), context);

        if (mailHost == null || mailHost.isBlank()) {
            log.info("[DEV MAIL FALLBACK] MessageId: {} | To: {} | Subject: {} | Template: {}",
                    email.getMessageId(), email.getTo(), email.getSubject(), email.getTemplateName());
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(email.getTo());
            helper.setSubject(email.getSubject());
            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
        } catch (Exception exception) {
            throw new IllegalStateException("Email delivery failed for message " + email.getMessageId(), exception);
        }
    }
}
