package com.example.auth.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.auth.mapper.UserMapper;
import com.example.auth.pojo.user.Do.UserDo;
import com.example.auth.pojo.user.Dto.PasswordLoginDto;
import com.example.auth.service.AuthService;
import com.example.common.domain.Result;
import com.example.common.enums.MsgEnum;
import com.example.common.jwt.JwtUtil;
import com.example.auth.utils.LoginUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private LoginUtil loginUtil;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> passwordLogin(PasswordLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + dto.getUsername();
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 2. 验证码验证
        if (!StringUtils.hasText(dto.getCaptcha()) || !StringUtils.hasText(dto.getCaptchaKey())) {
            return Result.error("请输入验证码");
        }

        String storedCaptcha = valueOperations.get("captcha:" + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return Result.error("验证码已过期");
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return Result.error("验证码错误");
        }
        stringRedisTemplate.delete("captcha:" + dto.getCaptchaKey());

        // 3. 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", dto.getUsername());
        UserDo user = userMapper.selectOne(queryWrapper);
        if(user == null){
            return Result.error(MsgEnum.USER_NOT_EXIST.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
//        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
//            return loginUtil.handleFailedLogin(dto.getUsername());
//        }
        if (!dto.getPassword().equals(user.getPassword())) {
            return loginUtil.handleFailedLogin(dto.getUsername());
        }

        // 5. 密码正确，清除错误计数
        loginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        return Result.success(MsgEnum.LOGIN_SUCCESS.getMsg(),jwtToken);
    }

    @Override
    public void getLineCaptchaStream(HttpServletResponse response) {
        try {
            // 生成验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey); // 在header中返回key
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key"); // 允许前端读取自定义header

            // 直接写入图片流
            lineCaptcha.write(response.getOutputStream());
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