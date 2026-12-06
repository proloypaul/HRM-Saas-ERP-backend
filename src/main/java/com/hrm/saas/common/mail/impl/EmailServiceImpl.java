package com.hrm.saas.common.mail.impl;

import com.hrm.saas.common.mail.EmailService;
import com.hrm.saas.common.mail.config.RabbitMqMailConfig;
import com.hrm.saas.common.mail.dto.EmailMessage;
import com.hrm.saas.domain.tenant.context.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void sendEmployeeInvitationEmail(String toEmail, String employeeName, String companyName, String inviteLink) {
        EmailMessage message = EmailMessage.builder()
                .messageId(UUID.randomUUID())
                .tenantId(TenantContext.getTenantId())
                .to(toEmail)
                .subject("You're invited to join " + companyName)
                .templateName("email/employee-invitation")
                .variables(Map.of(
                        "employeeName", employeeName,
                        "companyName", companyName,
                        "inviteLink", inviteLink
                ))
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMqMailConfig.MAIL_EXCHANGE,
                RabbitMqMailConfig.MAIL_ROUTING_KEY,
                message
        );

        log.info("Invitation email queued. Message ID: {}", message.getMessageId());
    }
}
