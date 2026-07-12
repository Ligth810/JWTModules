package com.example.api.captcha.controller;

import com.example.api.captcha.service.MathCaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mathcaptcha")
@Tag(name = "加减法验证码")
public class MathCaptchaController {

    @Autowired
    private MathCaptchaService mathCaptchaService;

    @PostMapping("/getMathjia")
    @Operation(summary = "获取加减法验证码")
    public void getMathjia(HttpServletResponse response) {
        mathCaptchaService.getMathjia(response);
    }

    @PostMapping("/getMathcheng")
    @Operation(summary = "获取乘法验证码（9以内）")
    public void getMathcheng(HttpServletResponse response) {
        mathCaptchaService.getMathcheng(response);
    }
}
