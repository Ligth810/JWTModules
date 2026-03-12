package com.example.api.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import com.example.api.service.CircleCaptchaService;
import com.example.common.domain.R;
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
public class CircleCaptchaServiceImpl implements CircleCaptchaService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public R getCircleCaptchaBase64() {
        try {
            // 生成圆圈干扰的验证码
            CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(200, 100, 4, 20);
            String code = circleCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，5分钟过期
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            ops.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 返回Base64图片和key
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", captchaKey);
            result.put("captchaImage", circleCaptcha.getImageBase64());

            return R.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail("生成验证码失败");
        }
    }

    @Override
    public void getCircleCaptchaStream(HttpServletResponse response) {
        try {
            // 生成圆圈干扰的验证码
            CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(200, 100, 4, 20);
            String code = circleCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，5分钟过期
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            ops.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 写入图片流
            circleCaptcha.write(response.getOutputStream());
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
