package com.example.api.captcha.service.impl;

import com.example.api.captcha.service.MathCaptchaService;
import com.example.common.core.constant.Constants;
import com.example.common.redis.utils.RedisUtils;
import com.google.code.kaptcha.Producer;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.time.Duration;
import java.util.Random;
import java.util.UUID;

@Service
public class MathCaptchaServiceImpl implements MathCaptchaService {

    @Resource
    private Producer producer;


    @Override
    public void getMathjia(HttpServletResponse response) {
        try {
            // 1. 生成两个随机数字（1-99）
            Random random = new Random();
            int num1 = random.nextInt(99) + 1;
            int num2 = random.nextInt(99) + 1;

            // 2. 随机决定加法或减法（50%概率）
            boolean isAddition = random.nextBoolean();
            int result;
            String operator;

            if (isAddition) {
                operator = "+";
                result = num1 + num2;
            } else {
                if (num1 < num2) {
                    int temp = num1;
                    num1 = num2;
                    num2 = temp;
                }
                operator = "-";
                result = num1 - num2;
            }

            // 3. 生成验证码图片
            BufferedImage image = producer.createImage(num1 + operator + num2 + "=?");
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 4. 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, result, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 5. 设置响应头
            response.setContentType("image/jpeg");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 6. 直接写入图片流
            try (OutputStream out = response.getOutputStream()) {
                ImageIO.write(image, "jpg", out);
                out.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成验证码失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public void getMathcheng(HttpServletResponse response) {
        try {
            // 1. 生成两个随机数字（1-9）
            Random random = new Random();
            int num1 = random.nextInt(9) + 1;
            int num2 = random.nextInt(9) + 1;

            // 2. 计算乘法结果
            int result = num1 * num2;

            // 3. 生成验证码图片
            BufferedImage image = producer.createImage(num1 + "×" + num2 + "=?");
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 4. 存储到Redis，2分钟过期
            RedisUtils.setCacheObject("captcha:" + captchaKey, result, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 5. 设置响应头
            response.setContentType("image/jpeg");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 6. 直接写入图片流
            try (OutputStream out = response.getOutputStream()) {
                ImageIO.write(image, "jpg", out);
                out.flush();
            }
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
