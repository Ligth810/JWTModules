package com.example.api.captcha.controller;

import com.example.api.captcha.service.ShearCaptchaService;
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
@RequestMapping("/shearCaptcha")
@Tag(name = "扭曲干扰验证码")
public class ShearCaptchaController {

    @Autowired
    private ShearCaptchaService shearCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取扭曲干扰验证码（Base64编码方式）")
    public R<Map<String, String>> getShearCaptchaBase64() {
        return shearCaptchaService.getShearCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取扭曲干扰验证码（图片流方式）")
    public void getShearCaptchaStream(HttpServletResponse response) {
        shearCaptchaService.getShearCaptchaStream(response);
    }
}
