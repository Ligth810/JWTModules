package com.example.api.captcha.service;

import jakarta.servlet.http.HttpServletResponse;

public interface MathCaptchaService {

    /**
     * @description 加法验证码
     * @author 黄家力
     * @date 2026/7/12 17:51
     */
     void getMathjia(HttpServletResponse response);


    /**
     * @description 乘法验证码
     * @author 黄家力
     * @date 2026/7/12 17:52
     */
     void getMathcheng(HttpServletResponse response);
}
