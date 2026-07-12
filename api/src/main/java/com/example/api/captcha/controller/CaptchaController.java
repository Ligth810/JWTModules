package com.example.api.captcha.controller;

import com.example.api.captcha.service.CaptchaService;
import com.example.common.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@Validated
@RestController
@Tag(name = "综合验证码接口")
@RequestMapping("/captchaPlus")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    @PostMapping("/picCode")
    @Operation(summary = "图形验证码")
    public R<Map<String, String>> getCode() {
        return captchaService.generateCaptcha();
    }

    @PostMapping(value = "/picCodeStream")
    @Operation(summary = "图形验证码(流式)")
    public void getCodeStream(HttpServletResponse response) {
        captchaService.picCodeStream(response);
    }
}
