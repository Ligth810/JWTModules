package com.example.systemApi.service;

import jakarta.mail.MessagingException;

public interface EmailCodeService {

    void sendEmailCode(String email, String code) throws MessagingException;
}
