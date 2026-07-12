package com.example.api.email.service;

import com.example.common.email.Dto.sendHtmlDto;
import com.example.common.email.Dto.sendSimpleMailDto;
import jakarta.mail.MessagingException;

/**
 * 邮件验证码服务接口
 */
public interface EmailService {

    void sendSimpleMail(sendSimpleMailDto dto);

    void sendHtmlMail(sendHtmlDto dto) throws MessagingException;

    void sendAttachmentsMail(String to, String subject, String content, String filePath) throws MessagingException;
}