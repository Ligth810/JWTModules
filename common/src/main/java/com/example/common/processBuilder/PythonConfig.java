package com.example.common.processBuilder;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "python")
public class PythonConfig {
    private String scriptPath;
    private String interpreter;
    private int timeoutSeconds;
    private boolean enabled = true;
}