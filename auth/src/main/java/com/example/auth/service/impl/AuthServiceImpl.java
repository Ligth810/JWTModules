package com.example.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.auth.Dto.PasswordLoginDto;
import com.example.auth.Dto.SimpleLoginDto;
import com.example.auth.service.AuthService;
import com.example.common.core.domain.R;
import com.example.common.core.enums.KeysEnum;
import com.example.common.core.enums.MsgEnum;
import com.example.common.core.constant.Constants;
import com.example.common.core.utils.jwt.JwtUtil;
import com.example.common.redis.utils.RedisUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.entity.UserDo;
import com.example.auth.utils.LoginUtil;
import jakarta.annotation.Resource;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.Duration;
import java.util.*;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Resource
    private UserMapper userMapper;

    @Override
    public R<String> passwordLogin(PasswordLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + dto.getUsername();

        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            Long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 2. 验证码验证
        if (!StringUtils.hasText(dto.getCaptcha()) || !StringUtils.hasText(dto.getCaptchaKey())) {
            return R.fail("请输入验证码");
        }

        String storedCaptcha = RedisUtils.getCacheObject("captcha:" + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return R.fail("验证码已过期");
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return R.fail("验证码错误");
        }
        RedisUtils.deleteObject("captcha:" + dto.getCaptchaKey());

        // 3. 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", dto.getUsername());
        UserDo user = userMapper.selectOne(queryWrapper);
        if(user == null){
            return R.fail(MsgEnum.USER_NOT_EXIST.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return LoginUtil.handleFailedLogin(dto.getUsername());
        }
//        if (!dto.getPassword().equals(user.getPassword())) {
//            return LoginUtil.handleFailedLogin(dto.getUsername());
//        }

        // 5. 密码正确，清除错误计数
        LoginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);

        // 将token存入Redis，设置过期时间24小时
        RedisUtils.setCacheObject(jwtToken, jwtToken, Duration.ofHours(Constants.LOGINFAIL_EXPIRATION));

        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(),jwtToken);
    }

    @Override
    public R<String> simpleLogin(SimpleLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + dto.getUsername();

        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 3. 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", dto.getUsername());
        UserDo user = userMapper.selectOne(queryWrapper);
        if(user == null){
            return R.fail(MsgEnum.USER_NOT_EXIST.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!cn.hutool.crypto.digest.BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return LoginUtil.handleFailedLogin(dto.getUsername());
        }

        // 5. 密码正确，清除错误计数
        LoginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);

        // 将token存入Redis，设置过期时间12小时
        RedisUtils.setCacheObject(jwtToken, jwtToken, Duration.ofHours(Constants.LOGINFAIL_EXPIRATION));

        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        return R.ok(MsgEnum.LOGIN_SUCCESS.getMsg(),jwtToken);
    }
}