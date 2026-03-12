package com.example.auth.utils;

import com.example.auth.pojo.user.Do.UserDo;
import com.example.common.domain.Result;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class LoginUtil {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 处理登录失败
     */
    public Result<String> handleFailedLogin(String username, UserDo user) {
        String failKey = "login:fail:" + username;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 获取当前失败次数
        String failCountStr = valueOperations.get(failKey);
        int failCount = failCountStr == null ? 0 : Integer.parseInt(failCountStr);

        // 失败次数加1
        failCount++;
        valueOperations.set(failKey, String.valueOf(failCount), 24, TimeUnit.HOURS);

        // 如果失败次数达到5次，锁定账号
        if (failCount >= 5) {
            String lockKey = "login:lock:" + username;
            // 锁定15分钟
            valueOperations.set(lockKey, "locked", 15, TimeUnit.MINUTES);
            return Result.error("密码错误次数过多，账号已被锁定15分钟");
        }

        // 返回剩余尝试次数
        int remainingAttempts = 5 - failCount;
        String errorMsg = "用户名或密码错误";
        if (remainingAttempts > 0) {
            errorMsg += "，剩余尝试次数：" + remainingAttempts + "次";
        } else {
            errorMsg += "，账号已被锁定";
        }
        return Result.error(errorMsg);
    }

    /**
     * 清除登录失败计数
     */
    public void clearLoginFailureCount(String username) {
        String failKey = "login:fail:" + username;
        stringRedisTemplate.delete(failKey);

        // 同时清除锁定状态（如果存在）
        String lockKey = "login:lock:" + username;
        stringRedisTemplate.delete(lockKey);
    }
}
