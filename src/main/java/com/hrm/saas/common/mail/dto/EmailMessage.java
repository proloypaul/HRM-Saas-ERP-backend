package com.hrm.saas.common.mail.dto;

import lombok.*;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailMessage implements Serializable {
    private UUID messageId;
    private UUID tenantId;
    private String to;
    private String subject;
    private String templateName;
    private Map<String, Object> variables;
}
