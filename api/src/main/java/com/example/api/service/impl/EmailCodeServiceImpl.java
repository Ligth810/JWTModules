package com.example.api.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.example.api.service.EmailCodeService;
import com.example.common.email.utils.MailUtils;
import jakarta.annotation.Resource;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EmailCodeServiceImpl implements EmailCodeService {

    @Resource
    private MailUtils mailUtil;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    private static final String EMAIL_CODE_PREFIX = "email:code:";

    @Override
    public void sendEmailCode(String email, String code) throws MessagingException {
        // 如果code为空，生成随机6位数字
        if (code == null || code.trim().isEmpty()) {
            code = RandomUtil.randomNumbers(6);
        }

        // 1.保存到Redis
        String key = EMAIL_CODE_PREFIX + email;
        redisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);

        // 2. 发送邮件
        log.info("开始发送邮箱验证码到: {}，验证码: {}", email, code);
        String subject = "【房价预测系统】邮箱验证码";
        String content = buildEmailContent(code);
        mailUtil.sendHtmlMail(email, subject, content);
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(String code) {
        String emailTemplate = """
            <div style="max-width:600px;margin:0 auto;font-family:'Microsoft YaHei',Arial,sans-serif;">
                <div style="background-color:#f8f8f8;padding:20px;border-radius:5px;">
                    <h2 style="color:#333;margin-bottom:20px;">尊敬的用户：</h2>
                    
                    <p style="font-size:16px;color:#666;line-height:1.6;">
                        您好！感谢您使用房价预测系统，您的邮箱验证码为：
                    </p>
                    
                    <div style="background-color:#fff;padding:20px;border-radius:5px;margin:20px 0;text-align:center;">
                        <span style="font-size:32px;font-weight:bold;color:#ff8c00;letter-spacing:5px;">%s</span>
                    </div>
                    
                    <p style="font-size:14px;color:#999;">
                        <span style="color:#ff6b6b;">温馨提示：</span><br>
                        • 验证码有效期5分钟，请尽快填写完成操作<br>
                        • 请勿将验证码透露给他人<br>
                        • 如非本人操作，请忽略此邮件
                    </p>
                    
                    <div style="margin-top:30px;padding-top:20px;border-top:1px solid #ddd;">
                        <p style="font-size:12px;color:#999;text-align:center;">
                            房价预测系统<br>
                            联系我们：15078314216<br>
                            此为系统邮件，请勿回复
                        </p>
                    </div>
                </div>
            </div>
        """;
        return String.format(emailTemplate, code);
    }
}