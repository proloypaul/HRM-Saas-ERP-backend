package com.hrm.saas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.security.platform-cookie")
public class PlatformCookieProperties {
    private String name;
    private String accessCookieName;
    private boolean httpOnly;
    private boolean secure;
    private String sameSite;
    private String domain;
    private String path;
    private String refreshPath;
    private Duration maxAge;

    public String getDomain() {
        return (domain != null && !domain.isBlank()) ? domain.trim() : null;
    }
}
