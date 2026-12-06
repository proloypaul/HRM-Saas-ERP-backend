package com.hrm.saas.common.mail.consumer;

import com.hrm.saas.common.mail.config.RabbitMqMailConfig;
import com.hrm.saas.common.mail.dto.EmailMessage;
import com.hrm.saas.common.mail.provider.EmailProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailConsumer {

    private final EmailProvider emailProvider;

    @RabbitListener(queues = RabbitMqMailConfig.MAIL_QUEUE)
    public void consumeEmailMessage(EmailMessage message) {
        log.info("Processing email message: {}", message.getMessageId());
        emailProvider.sendEmail(message);
        log.info("Email submitted successfully: {}", message.getMessageId());
    }
}
