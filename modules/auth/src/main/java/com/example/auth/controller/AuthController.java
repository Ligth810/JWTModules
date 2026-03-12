package com.example.auth.controller;

import com.example.api.service.LineCaptchaService;
import com.example.auth.pojo.user.Dto.PasswordLoginDto;
import com.example.auth.service.AuthService;
import com.example.common.domain.Result;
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
    private AuthService userService;

    @Autowired
    private LineCaptchaService lineCaptchaService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<String> login(@Valid @RequestBody PasswordLoginDto dto) {
        return userService.passwordLogin(dto);
    }

    @PostMapping("/getLineCaptcha")
    @Operation(summary = "获取线段干扰验证码（图片流方式）")
    public void getLineCaptchaStream(HttpServletResponse response) {
        lineCaptchaService.getLineCaptchaStream(response);
    }
}