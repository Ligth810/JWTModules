package com.example.api.email.service;

import jakarta.mail.MessagingException;

public interface EmailCodeService {

    void sendEmailCode(String email, String code) throws MessagingException;
}
