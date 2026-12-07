package com.hrm.saas.common.mail;

public interface EmailService {
    void sendEmployeeInvitationEmail(String toEmail, String employeeName, String companyName, String inviteLink);
}
