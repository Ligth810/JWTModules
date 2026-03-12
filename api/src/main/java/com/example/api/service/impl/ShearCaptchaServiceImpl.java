package com.example.api.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import com.example.api.service.ShearCaptchaService;
import com.example.common.domain.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class ShearCaptchaServiceImpl implements ShearCaptchaService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<Map<String, String>> getShearCaptchaBase64() {
        try {
            // 生成扭曲干扰的验证码
            // 参数：宽200，高100，验证码字符数4，干扰线宽度4
            ShearCaptcha shearCaptcha = CaptchaUtil.createShearCaptcha(200, 100, 4, 4);
            String code = shearCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，5分钟过期
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            ops.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 返回Base64图片和key
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", captchaKey);
            result.put("captchaImage", shearCaptcha.getImageBase64());

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成验证码失败");
        }
    }

    @Override
    public void getShearCaptchaStream(HttpServletResponse response) {
        try {
            // 生成扭曲干扰的验证码
            ShearCaptcha shearCaptcha = CaptchaUtil.createShearCaptcha(200, 100, 4, 4);
            String code = shearCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，5分钟过期
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            ops.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 写入图片流
            shearCaptcha.write(response.getOutputStream());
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
