package com.example.api.captcha.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.example.api.captcha.service.LineCaptchaService;
import com.example.common.core.domain.R;
import com.example.common.core.constant.Constants;
import com.example.common.redis.utils.RedisUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class LineCaptchaServiceImpl implements LineCaptchaService {

    @Override
    public R<Map<String, String>> getLineCaptchaBase64() {
        try {
            // 生成线段干扰的验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID(); // 生成唯一的key

            // 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 准备返回数据
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", captchaKey);
            result.put("captchaImage", lineCaptcha.getImageBase64()); // 获取base64编码的图片

            return R.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail("生成验证码失败");
        }
    }

    @Override
    public void getLineCaptchaStream(HttpServletResponse response) {
        try {
            // 生成验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey); // 在header中返回key
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key"); // 允许前端读取自定义header

            // 直接写入图片流
            lineCaptcha.write(response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成验证码失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}
