package com.example.api.captcha.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import com.example.api.captcha.service.ShearCaptchaService;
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
public class ShearCaptchaServiceImpl implements ShearCaptchaService {

    @Override
    public R<Map<String, String>> getShearCaptchaBase64() {
        try {
            // 生成扭曲干扰的验证码
            // 参数：宽200，高100，验证码字符数4，干扰线宽度4
            ShearCaptcha shearCaptcha = CaptchaUtil.createShearCaptcha(200, 100, 4, 4);
            String code = shearCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 返回Base64图片和key
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", captchaKey);
            result.put("captchaImage", shearCaptcha.getImageBase64());

            return R.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail("生成验证码失败");
        }
    }

    @Override
    public void getShearCaptchaStream(HttpServletResponse response) {
        try {
            // 生成扭曲干扰的验证码
            ShearCaptcha shearCaptcha = CaptchaUtil.createShearCaptcha(200, 100, 4, 4);
            String code = shearCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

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
