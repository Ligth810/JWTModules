package com.example.auth.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.auth.mapper.UserMapper;
import com.example.auth.pojo.user.Do.UserDo;
import com.example.auth.pojo.user.Dto.RegisterDto;
import com.example.auth.pojo.user.Dto.UpdatePasswordDto;
import com.example.auth.utils.LoginUtil;
import com.example.common.domain.Result;
import com.example.common.encrypt.AES.AESEncrypt;
import com.example.common.encrypt.SM4.Sm4Utils;
import com.example.common.enums.MsgEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.utils.ThreadLocalUtil;
import com.example.auth.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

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
        UserDo user = userMapper.selectOne(new QueryWrapper<UserDo>().eq("username", dto.getUsername()));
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