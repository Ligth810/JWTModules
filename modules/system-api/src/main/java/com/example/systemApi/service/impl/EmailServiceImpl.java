package com.example.systemApi.service.impl;

import com.example.systemApi.dto.sendHtmlDto;
import com.example.systemApi.dto.sendSimpleMailDto;
import com.example.common.mail.utils.MailUtils;
import com.example.systemApi.service.EmailService;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired
    private MailUtils mailUtil;

    @Override
    public void sendSimpleMail(sendSimpleMailDto dto) {
        mailUtil.sendSimpleMail(dto.getTo(), dto.getSubject(), dto.getContent());
    }

    @Override
    public void sendHtmlMail(sendHtmlDto dto) throws MessagingException {
        mailUtil.sendHtmlMail(dto.getTo(), dto.getSubject(), dto.getContent());
    }

    @Override
    public void sendAttachmentsMail(String to, String subject, String content, String filePath) throws MessagingException {
        mailUtil.sendAttachmentsMail(to, subject, content, filePath);
    }
}