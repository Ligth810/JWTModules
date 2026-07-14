package com.example.auth.controller;

import com.example.api.captcha.service.LineCaptchaService;
import com.example.auth.Dto.PasswordLoginDto;
import com.example.auth.Dto.SimpleLoginDto;
import com.example.auth.service.AuthService;
import com.example.common.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/auth")
@Tag(name = "用户管理接口")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private LineCaptchaService lineCaptchaService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public R<String> login(@Valid @RequestBody PasswordLoginDto dto) {
        return R.ok(authService.passwordLogin(dto));
    }

    @PostMapping("/getLineCaptcha")
    @Operation(summary = "获取线段干扰验证码（图片流方式）")
    public void getLineCaptchaStream(HttpServletResponse response) {
        lineCaptchaService.getLineCaptchaStream(response);
    }

    @PostMapping("/simpleLogin")
    @Operation(summary = "简单登录")
    public R<String> simpleLogin(@Valid @RequestBody SimpleLoginDto dto) {
        return authService.simpleLogin(dto);
    }
}