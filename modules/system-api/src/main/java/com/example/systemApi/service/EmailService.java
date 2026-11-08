package com.example.systemApi.service;

import com.example.systemApi.Dto.sendHtmlDto;
import com.example.systemApi.Dto.sendSimpleMailDto;
import jakarta.mail.MessagingException;

/**
 * 邮件验证码服务接口
 */
public interface EmailService {

    void sendSimpleMail(sendSimpleMailDto dto);

    void sendHtmlMail(sendHtmlDto dto) throws MessagingException;

    void sendAttachmentsMail(String to, String subject, String content, String filePath) throws MessagingException;
}