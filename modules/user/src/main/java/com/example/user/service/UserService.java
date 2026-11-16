package com.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.user.pojo.entity.UserDo;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.pojo.dto.user.RegisterDto;
import com.example.user.pojo.dto.user.UpdatePasswordDto;

public interface UserService {

    /**
     * @description 用户注册
     * @author 黄家力
     * @date 2025/12/29 下午9:09
     * @param dto
     */
    R<String> register(RegisterDto dto);

    /**
     * @description 登出
     * @author 黄家力
     * @date 2025/12/29 下午9:17
     * @param  token
     */
    R<String> logout(String token);

    /**
     * @description 获取用户信息
     * @author 黄家力
     * @date 2025/12/29 下午9:18
     * @param token
     * @return R<User>
     */
    R<UserDo> getUserInfo();

    /**
     * @description 修改用户密码
     * @author 黄家力
     * @date 2025/12/29 下午9:19
     * @param dto, token
     */
    R<String> updatePassword(UpdatePasswordDto dto, String token);

    /**
     * @description 查询用户列表
     * @author 黄家力
     * @date 2026/3/10 10:41
     * @param
     * @return
     */
    Page<UserDo> selectUserList(PageParam pageParam);
}