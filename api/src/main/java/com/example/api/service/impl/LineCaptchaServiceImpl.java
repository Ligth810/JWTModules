package com.example.api.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.example.api.service.LineCaptchaService;
import com.example.common.domain.Result;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class LineCaptchaServiceImpl implements LineCaptchaService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<Map<String, String>> getLineCaptchaBase64() {
        try {
            // 生成线段干扰的验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID(); // 生成唯一的key

            // 将验证码存储到Redis中，设置过期时间为5分钟
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 准备返回数据
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", captchaKey);
            result.put("captchaImage", lineCaptcha.getImageBase64()); // 获取base64编码的图片

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成验证码失败");
        }
    }
    @Override
    public void getLineCaptchaStream(HttpServletResponse response) {
        try {
            // 生成验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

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
