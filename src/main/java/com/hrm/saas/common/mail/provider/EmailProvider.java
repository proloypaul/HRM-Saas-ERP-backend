package com.hrm.saas.common.mail.provider;

import com.hrm.saas.common.mail.dto.EmailMessage;

/**
 * Provider-agnostic email delivery contract.
 * Initial implementation uses JavaMailSender + SMTP; future implementations can use AWS SES or SendGrid.
 */
public interface EmailProvider {
    void sendEmail(EmailMessage message);
}
