package com.example.common.mail.config;

import com.example.common.mail.config.properties.MailProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import java.util.Properties;

/**
 * 邮件配置类
 */
@Configuration
@EnableConfigurationProperties(MailProperties.class)
public class MailConfiguration {

    @Bean
    @ConditionalOnProperty(value = "spring.mail.enabled", havingValue = "true")
    public JavaMailSender javaMailSender(MailProperties mailProperties) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // 基本配置
        mailSender.setHost(mailProperties.getHost());
        mailSender.setPort(mailProperties.getPort());
        mailSender.setUsername(mailProperties.getUsername());
        mailSender.setPassword(mailProperties.getPassword());
        mailSender.setDefaultEncoding(mailProperties.getDefaultEncoding());
        mailSender.setProtocol(mailProperties.getProtocol());
        
        // 邮件属性配置
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", mailProperties.getProtocol());
        props.put("mail.smtp.auth", mailProperties.getAuth());
        props.put("mail.smtp.ssl.enable", mailProperties.getSslEnable());
        props.put("mail.smtp.starttls.enable", mailProperties.getStarttlsEnable());
        props.put("mail.smtp.timeout", mailProperties.getTimeout());
        props.put("mail.smtp.connectiontimeout", mailProperties.getConnectionTimeout());
        
        // SSL配置
        if (Boolean.TRUE.equals(mailProperties.getSslEnable())) {
            props.put("mail.smtp.ssl.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.ssl.socketFactory.fallback", "false");
            props.put("mail.smtp.socketFactory.port", mailProperties.getPort());
        }
        // DEBUG模式
        props.put("mail.debug", "false");
        return mailSender;
    }
}