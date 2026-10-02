package com.example.api.captcha.service;

import com.example.common.core.domain.R;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

public interface LineCaptchaService {

    /**
     *@Description 生成线段干扰的验证码（Base64编码方式）
     *@author 黄家力
     *@date 2025/12/30 11:11
     *@return 包含验证码key和Base64图片的Result
     */
    R<Map<String, String>> getLineCaptchaBase64();

    /**
     *@Description 获取线段干扰的验证码（图片流方式）
     *@param response HttpServletResponse，用于输出图片流
     *@author 黄家力
     *@date 2025/12/30 11:11
     */
    void getLineCaptchaStream(HttpServletResponse response);
}
