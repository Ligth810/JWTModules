package com.example.common.email.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "发送HTML邮件")
public class sendHtmlDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "收件人邮箱", example = "3398000671@qq.com")
    @NotBlank(message = "收件人不能为空")
    private String to;

    @Schema(description = "邮件主题")
    @NotBlank(message = "邮件主题不能为空")
    private String subject;

    @Schema(description = "HTML内容")
    @NotBlank(message = "HTML内容不能为空")
    private String content;
}
