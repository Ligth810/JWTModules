package com.example.api.controller;

import com.example.api.service.EmailCodeService;
import com.example.api.service.EmailService;
import com.example.common.domain.Result;
import com.example.common.email.Dto.SendEmailCodeDto;
import com.example.common.email.Dto.sendHtmlDto;
import com.example.common.email.Dto.sendSimpleMailDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/email")
@Tag(name = "邮件服务", description = "邮件验证码发送与验证接口")
@Validated
public class EmailController {

    @Autowired
    private EmailCodeService emailCodeService;

    @Autowired
    private EmailService mailService;

    // 临时文件存储目录
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");

    @PostMapping("/sendSimple")
    @Operation(summary = "发送简单邮件", description = "发送一个简单的文本邮件")
    public Result<String> sendSimpleMail(@Valid @RequestBody sendSimpleMailDto dto) {
        mailService.sendSimpleMail(dto);
        return Result.success("简单邮件发送成功");
    }

    @PostMapping("/sendHtml")
    @Operation(summary = "发送HTML邮件", description = "发送一个HTML格式的邮件")
    public Result<String> sendHtmlMail(@Valid @RequestBody sendHtmlDto dto) throws MessagingException {
        mailService.sendHtmlMail(dto);
        return Result.success("HTML邮件发送成功");
    }

    @PostMapping("/sendWithAttachment")
    @Operation(summary = "发送带附件的邮件", description = "发送一个带附件的邮件")
    public Result<String> sendWithAttachment(@RequestParam String to, @RequestParam String subject, @RequestParam String content, @RequestParam MultipartFile file) throws IOException, MessagingException {
        // 将上传的文件保存到临时目录
        Path tempFilePath = Path.of(TEMP_DIR, file.getOriginalFilename());
        Files.copy(file.getInputStream(), tempFilePath, StandardCopyOption.REPLACE_EXISTING);
        // 发送带附件的邮件
        mailService.sendAttachmentsMail(to, subject, content, tempFilePath.toString());
        // 删除临时文件
        Files.deleteIfExists(tempFilePath);
        return Result.success("带附件的邮件发送成功");
    }

    @PostMapping("/sendEmailCode")
    @Operation(summary = "发送邮件验证码")
    public Result<String> sendEmailCode(@Valid @RequestBody SendEmailCodeDto dto) throws MessagingException {
        emailCodeService.sendEmailCode(dto.getEmail(), dto.getCode());
        return Result.success("验证码发送成功");
    }
}