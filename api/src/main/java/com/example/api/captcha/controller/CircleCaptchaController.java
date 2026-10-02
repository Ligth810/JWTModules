package com.example.api.captcha.controller;

import com.example.api.captcha.service.CircleCaptchaService;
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
@RequestMapping("/circleCaptcha")
@Tag(name = "圆圈验证码接口")
public class CircleCaptchaController {

    @Autowired
    private CircleCaptchaService circleCaptchaService;

    @PostMapping("/base64")
    @Operation(summary = "获取圆圈验证码(base64编码)")
    public R<Map<String, String>> getCircleCaptchaBase64() {
        return circleCaptchaService.getCircleCaptchaBase64();
    }

    @PostMapping("/stream")
    @Operation(summary = "获取圆圈验证码(图片流)")
    public void getCircleCaptchaStream(HttpServletResponse response) {
        circleCaptchaService.getCircleCaptchaStream(response);
    }
}
