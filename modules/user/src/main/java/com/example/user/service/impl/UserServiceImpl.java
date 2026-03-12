package com.example.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.Result;
import com.example.common.encrypt.AES.AESEncrypt;
import com.example.common.encrypt.SM4.Sm4Utils;
import com.example.common.enums.MsgEnum;
import com.example.common.jwt.JwtUtil;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.utils.ThreadLocalUtil;
import com.example.user.mapper.UserMapper;
import com.example.user.pojo.user.Do.UserDo;
import com.example.user.pojo.user.Dto.PasswordLoginDto;
import com.example.user.pojo.user.Dto.RegisterDto;
import com.example.user.pojo.user.Dto.UpdatePasswordDto;
import com.example.user.service.UserService;
import com.example.user.utils.LoginUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private LoginUtil loginUtil;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> register(RegisterDto dto) {
        // 验证密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserDo user = userMapper.selectOne(new QueryWrapper<UserDo>().eq("username",dto.getUsername()));
        if (user != null) {
            return Result.error(MsgEnum.USER_EXIST.getMsg());
        }
        user = new UserDo();
        Date now = new Date();
        BeanUtils.copyProperties(dto, user);
        String uuid = UUID.randomUUID().toString();
        user.setId(uuid);
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userMapper.insert(user);
        return Result.success(MsgEnum.REGISTER_SUCCESS.getMsg());
    }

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
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return loginUtil.handleFailedLogin(dto.getUsername(), user);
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
    public Result<String> logout(String token) {
        // 从Redis中删除token
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(token);
        }
        return Result.success(MsgEnum.LOGOUT_SUCCESS.getMsg());
    }

    @Override
    public Result<UserDo> getUserInfo() {
        try {
            // 从ThreadLocal中获取用户信息
            Map<String, Object> claims = ThreadLocalUtil.get();
            if (claims == null) {
                return Result.error(MsgEnum.NOLOGIN_ERROR.getMsg());
            }

            Integer userId = (Integer) claims.get("id");
            UserDo user = userMapper.selectById(userId);
            user.setEmail(Sm4Utils.decrypt(user.getEmail()));
            user.setPhone(AESEncrypt.decrypt(user.getPhone()));
            if (user != null) {
                // 清除敏感信息
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error(MsgEnum.USER_NOT_EXIST.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取用户信息失败");
        }
    }

    @Override
    public Result<String> updatePassword(UpdatePasswordDto dto, String token) {
        // 1. 验证新密码一致性
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的新密码不一致");
        }

        // 2. 从ThreadLocal获取用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        if (claims == null) {
            return Result.error(MsgEnum.NOLOGIN_ERROR.getMsg());
        }

        Integer userId = (Integer) claims.get("id");
        UserDo user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error(MsgEnum.USER_NOT_EXIST.getMsg());
        }

        // 3. 验证原密码
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        // 4. 更新密码
        user.setPassword(BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt()));
        userMapper.updateById(user);

        // 5. 清理token
        String cleanToken = token.replace("Bearer ", "").trim();
        stringRedisTemplate.delete(cleanToken);
        return Result.success("密码修改成功,请重新登录");
    }

    @Override
    public Page<UserDo> selectUserList(PageParam pageParam) {
        if(pageParam == null){
            List<UserDo> list = userMapper.selectList();
            Page<UserDo> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return userMapper.selectUserList(pageParam.build());
    }
}