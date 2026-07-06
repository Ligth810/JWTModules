package com.example.api.controller;

import com.google.code.kaptcha.Producer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
@Tag(name = "加减法验证码")
public class CaptchaController {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private Producer producer;

    @PostMapping("number.jpg")
    @Operation(summary = "获取加减法验证码")
    public void number(HttpServletResponse response) throws IOException {

        // 1. 生成两个随机数字（1-9避免0的干扰）
        Random random = new Random();
        int num1 = random.nextInt(99) + 1;
        int num2 = random.nextInt(99) + 1;

        // 2. 随机决定加法或减法（50%概率）
        boolean isAddition = random.nextBoolean();
        int result;
        String operator;

        if(isAddition) {
            // 加法运算
            operator = "+";
            result = num1 + num2;
        } else {
            // 减法运算（确保结果非负）
            if(num1 < num2) {
                // 交换数字避免负数
                int temp = num1;
                num1 = num2;
                num2 = temp;
            }
            operator = "-";
            result = num1 - num2;
        }

        // 3. 生成验证码图片
        BufferedImage image = producer.createImage(num1 + operator + num2 + "=?");

        // 4. 存储结果到Redis（带60秒过期）
        String captchaKey = "captcha_" + UUID.randomUUID().toString();
        stringRedisTemplate.opsForValue().set("captcha:" + captchaKey, String.valueOf(result), 5, TimeUnit.MINUTES);
        // 基础设置
        response.setContentType("image/jpeg");
        response.setHeader("Captcha-Key", captchaKey);
        response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

        // 5. 输出图片
        try (OutputStream out = response.getOutputStream()) {
            ImageIO.write(image, "jpg", out);
            out.flush();
        }
    }

    @PostMapping("/multiply")
    @Operation(summary = "获取乘法验证码（9以内）")
    public void multiply(HttpServletResponse response) throws IOException {

        // 1. 生成两个随机数字（1-9）
        Random random = new Random();
        int num1 = random.nextInt(9) + 1;
        int num2 = random.nextInt(9) + 1;

        // 2. 计算乘法结果
        int result = num1 * num2;

        // 3. 生成验证码文本格式：如 "3×4=?"
        String captchaText = num1 + "×" + num2 + "=?";

        // 4. 生成验证码图片
        BufferedImage image = producer.createImage(captchaText);

        // 5. 存储结果到Redis（5分钟过期）
        String captchaKey = "captcha_" + UUID.randomUUID();
        stringRedisTemplate.opsForValue().set(
                "captcha:" + captchaKey,
                String.valueOf(result),
                5,
                TimeUnit.MINUTES
        );

        // 6. 设置响应头
        response.setContentType("image/jpeg");
        response.setHeader("Captcha-Key", captchaKey);
        response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

        // 7. 输出图片
        try (OutputStream out = response.getOutputStream()) {
            ImageIO.write(image, "jpg", out);
            out.flush();
        }
    }
}
