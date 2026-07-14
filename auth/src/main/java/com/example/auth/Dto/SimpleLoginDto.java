package com.example.auth.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "简单登录dto")
public class SimpleLoginDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户名")
    @NotBlank(message = "请输入用户名")
    private String username;

    @Schema(description = "密码")
    @NotBlank(message = "请输入密码")
    private String password;
}