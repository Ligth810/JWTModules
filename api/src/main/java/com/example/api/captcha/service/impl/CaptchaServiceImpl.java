package com.example.api.captcha.service.impl;

import cn.hutool.captcha.AbstractCaptcha;
import cn.hutool.captcha.generator.CodeGenerator;
import cn.hutool.core.util.RandomUtil;
import com.example.api.captcha.service.CaptchaService;
import com.example.common.captcha.CaptchaProperties;
import com.example.common.constant.GlobalConstants;
import com.example.common.domain.R;
import com.example.common.domain.ServiceException;
import com.example.common.email.properties.MailProperties;
import com.example.common.email.utils.MailUtils;
import com.example.common.enums.CaptchaType;
import com.example.common.file.Constants;
import com.example.common.ratelimiter.annotation.RateLimiter;
import com.example.common.ratelimiter.enums.LimitType;
import com.example.common.redis.utils.RedisUtils;
import com.example.common.utils.SpringUtils;
import com.example.common.utils.StringUtils;
import com.example.common.utils.reflect.ReflectUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class CaptchaServiceImpl implements CaptchaService {

    @Resource
    private CaptchaProperties captchaProperties;

    @Resource
    private MailProperties mailProperties;

    @Override
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    public R<Map<String, String>> generateCaptcha() {
        // 检查验证码是否开启
        if (!captchaProperties.getEnable()) {
            Map<String, String> result = new HashMap<>();
            result.put("captchaEnabled", "false");
            return R.ok(result);
        }

        // 生成唯一标识
        String captchaKey = GlobalConstants.GLOBAL_REDIS_KEY + UUID.randomUUID();

        // 生成验证码
        CaptchaType captchaType = captchaProperties.getType();
        boolean isMath = CaptchaType.MATH == captchaType;
        Integer length = isMath ? captchaProperties.getNumberLength() : captchaProperties.getCharLength();

        CodeGenerator codeGenerator = ReflectUtils.newInstance(captchaType.getClazz(), length);
        AbstractCaptcha captcha = SpringUtils.getBean(captchaProperties.getCategory().getClazz());
        captcha.setGenerator(codeGenerator);
        captcha.createCode();

        // 处理验证码结果
        String code = captcha.getCode();
        if (isMath) {
            ExpressionParser parser = new SpelExpressionParser();
            Expression exp = parser.parseExpression(StringUtils.remove(code, "="));
            code = exp.getValue(String.class);
        }

        // 存入Redis
        RedisUtils.setCacheObject("captcha:" +captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

        // 返回结果
        Map<String, String> result  = new HashMap<>();
        result.put("Captcha-Key", captchaKey);
        result.put("captchaImage", captcha.getImageBase64());

        return R.ok(result);
    }

    @Override
    public void picCodeStream(HttpServletResponse response) {
        try {
            boolean captchaEnabled = captchaProperties.getEnable();
            if (!captchaEnabled) {
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                response.getWriter().write("验证码功能已关闭");
                return;
            }

            String captchaKey = GlobalConstants.GLOBAL_REDIS_KEY + UUID.randomUUID();
            CaptchaType captchaType = captchaProperties.getType();
            boolean isMath = CaptchaType.MATH == captchaType;
            Integer length = isMath ? captchaProperties.getNumberLength() : captchaProperties.getCharLength();
            CodeGenerator codeGenerator = ReflectUtils.newInstance(captchaType.getClazz(), length);
            AbstractCaptcha captcha = SpringUtils.getBean(captchaProperties.getCategory().getClazz());
            captcha.setGenerator(codeGenerator);
            captcha.createCode();

            String code = captcha.getCode();
            if (isMath) {
                ExpressionParser parser = new SpelExpressionParser();
                Expression exp = parser.parseExpression(StringUtils.remove(code, "="));
                code = exp.getValue(String.class);
            }

            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 输出图片
            ServletOutputStream out = response.getOutputStream();
            out.write(captcha.getImageBytes());
            out.flush();
            out.close();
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
