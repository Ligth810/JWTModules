package com.example.auth.utils;

import com.example.common.core.domain.R;
import com.example.common.core.enums.KeysEnum;
import com.example.common.core.constant.Constants;
import com.example.common.redis.utils.RedisUtils;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class LoginUtil {

    /**
     * 处理登录失败
     */
    public static R<String> handleFailedLogin(String username) {
        String failKey = KeysEnum.LOGIN_FAIL_KEY.getKey() + username;

        // 获取当前失败次数
        Integer failCount = RedisUtils.getCacheObject(failKey);
        if (failCount == null) {
            failCount = 0;
        }

        // 失败次数加1
        failCount++;
        RedisUtils.setCacheObject(failKey, failCount, Duration.ofHours(Constants.LOGINFAIL_EXPIRATION));

        // 如果失败次数达到5次，锁定账号
        if (failCount >= 5) {
            String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + username;
            // 锁定15分钟
            RedisUtils.setCacheObject(lockKey, "locked", Duration.ofMinutes(Constants.LOGINFAIL_LOCKTIME));
            return R.fail("密码错误次数过多，账号已被锁定15分钟");
        }

        // 返回剩余尝试次数
        int remainingAttempts = 5 - failCount;
        String errorMsg = "用户名或密码错误";
        if (remainingAttempts > 0) {
            errorMsg += "，剩余尝试次数：" + remainingAttempts + "次";
        } else {
            errorMsg += "，账号已被锁定";
        }
        return R.fail(errorMsg);
    }

    /**
     * 清除登录失败计数
     */
    public static void clearLoginFailureCount(String username) {
        String failKey = KeysEnum.LOGIN_FAIL_KEY.getKey() + username;
        RedisUtils.deleteObject(failKey);
        // 同时清除锁定状态（如果存在）
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + username;
        RedisUtils.deleteObject(lockKey);
    }
}
