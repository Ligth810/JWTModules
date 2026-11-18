package com.example.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.utils.DateUtils;
import com.example.common.redis.utils.RedisUtils;
import com.example.user.mapper.UserMapper;
import com.example.user.mapper.UserTypeMapper;
import com.example.user.pojo.entity.UserDo;
import com.example.common.core.enums.MsgEnum;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.common.core.utils.ThreadLocalUtil;
import com.example.user.pojo.dto.user.RegisterDto;
import com.example.user.pojo.dto.user.UpdatePasswordDto;
import com.example.user.pojo.entity.UserTypeDo;
import com.example.user.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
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
    private UserTypeMapper userTypeMapper;

    @Override
    public R<String> register(RegisterDto dto) {
        // 验证密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, dto.getUsername()));
        if (user != null) {
            return R.fail(MsgEnum.USER_EXIST.getMsg());
        }
        Long userTypeDm = 1L;
        UserTypeDo userType= userTypeMapper.selectById(userTypeDm);
        user = new UserDo();
        Date now = new Date();
        BeanUtils.copyProperties(dto, user);
        user.setUserTypeName(userType.getTypeName());
        user.setUsername(dto.getUsername());
        user.setName("用户"+ DateUtils.dateTimeNow());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setSex(2L);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setUserTypeDm(userTypeDm);
        userMapper.insert(user);
        return R.ok(MsgEnum.REGISTER_SUCCESS.getMsg());
    }

    @Override
    public R<String> logout(String token) {
        // 从Redis中删除token
        if (StringUtils.hasText(token)) {
            RedisUtils.deleteObject(token);
        }
        return R.ok(MsgEnum.LOGOUT_SUCCESS.getMsg());
    }

    @Override
    public R<UserDo> getUserInfo() {
        try {
            // 从ThreadLocal中获取用户信息
            Map<String, Object> claims = ThreadLocalUtil.get();
            if (claims == null) {
                return R.fail(MsgEnum.NOLOGIN_ERROR.getMsg());
            }

            String userId = claims.get("id").toString();
            UserDo user = userMapper.selectById(userId);
            if (user != null) {
                // 清除敏感信息
                user.setPassword(null);
                return R.ok(user);
            } else {
                return R.fail(MsgEnum.USER_NOT_EXIST.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail("获取用户信息失败");
        }
    }

    @Override
    public R<String> updatePassword(UpdatePasswordDto dto, String token) {
        // 1. 验证新密码一致性
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return R.fail("两次输入的新密码不一致");
        }

        // 2. 从ThreadLocal获取用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        if (claims == null) {
            return R.fail(MsgEnum.NOLOGIN_ERROR.getMsg());
        }

        Integer userId = (Integer) claims.get("id");
        UserDo user = userMapper.selectById(userId);
        if (user == null) {
            return R.fail(MsgEnum.USER_NOT_EXIST.getMsg());
        }

        // 3. 验证原密码
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            return R.fail("原密码错误");
        }

        // 4. 更新密码
        user.setPassword(BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt()));
        userMapper.updateById(user);

        // 5. 清理token
        String cleanToken = token.replace("Bearer ", "").trim();
        RedisUtils.deleteObject(cleanToken);
        return R.ok("密码修改成功,请重新登录");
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