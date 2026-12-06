package com.hrm.saas.common.mail.impl;

import com.hrm.saas.common.mail.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Async
    @Override
    public void sendEmployeeInvitationEmail(String toEmail, String employeeName, String companyName, String inviteLink) {
        log.info("Sending ERP invitation email to '{}' ({}) for company '{}' with link: {}",
                toEmail, employeeName, companyName, inviteLink);
    }
}
