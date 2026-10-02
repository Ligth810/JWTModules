package com.example.api.captcha.controller;

import com.example.api.captcha.service.LineCaptchaService;
import com.example.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/lineCaptcha")
@Tag(name = "线段干扰验证码接口")
public class LineCaptchaController {

    @Autowired
    private LineCaptchaService lineCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取线段干扰验证码（Base64编码方式）")
    public R<Map<String, String>> getLineCaptchaBase64() {
        return lineCaptchaService.getLineCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取线段干扰验证码（图片流方式）")
    public void getLineCaptchaStream(HttpServletResponse response) {
        lineCaptchaService.getLineCaptchaStream(response);
    }
}
