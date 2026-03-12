package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.domain.Result;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.pojo.user.Do.UserDo;
import com.example.user.pojo.user.Dto.PasswordLoginDto;
import com.example.user.pojo.user.Dto.RegisterDto;
import com.example.user.pojo.user.Dto.UpdatePasswordDto;

public interface UserService {

    /**
     * @description 用户注册
     * @author 黄家力
     * @date 2025/12/29 下午9:09
     * @param dto
     */
    Result<String> register(RegisterDto dto);

    /**
     * @description 用户登录
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    Result<String> passwordLogin(PasswordLoginDto dto);

    /**
     * @description 登出
     * @author 黄家力
     * @date 2025/12/29 下午9:17
     * @param  token
     */
    Result<String> logout(String token);

    /**
     * @description 获取用户信息
     * @author 黄家力
     * @date 2025/12/29 下午9:18
     * @param token
     * @return Result<User>
     */
    Result<UserDo> getUserInfo();

    /**
     * @description 修改用户密码
     * @author 黄家力
     * @date 2025/12/29 下午9:19
     * @param dto, token
     */
    Result<String> updatePassword(UpdatePasswordDto dto, String token);

    /**
     * @description 查询用户列表
     * @author 黄家力
     * @date 2026/3/10 10:41
     * @param
     * @return
     */
    Page<UserDo> selectUserList(PageParam pageParam);
}