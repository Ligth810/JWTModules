package com.example.api.captcha.service;

import com.example.common.core.domain.R;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

public interface ShearCaptchaService {

    /**
    *@Description 生成扭曲干扰验证码（Base64编码方式）
    *@author 黄家力
    *@date 2025/12/30 11:15
    */
    R<Map<String, String>> getShearCaptchaBase64();

    /**
    *@Description 生成扭曲干扰验证码（图片流方式）
    *@param response HttpServletResponse，用于输出图片流
    *@author 黄家力
    *@date 2025/12/30 11:15
    */
    void getShearCaptchaStream(HttpServletResponse response);
}
