package com.example.api.captcha.service;

import com.example.common.core.domain.R;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

public interface CaptchaService {

    /**
     * 生成图形验证码
     * @author 黄家力
     * @return 验证码VO
     */
    R<Map<String, String>> generateCaptcha();

    /**
     * @description 生成图形验证码（流式输出）
     * @author 黄家力
     * @date 2026/7/12 17:52
     */
    void picCodeStream(HttpServletResponse response);
}
