package com.example.auth.service;

import com.example.auth.pojo.user.Dto.PasswordLoginDto;
import com.example.common.domain.Result;

public interface AuthService {

    /**
     * @description 用户登录
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    Result<String> passwordLogin(PasswordLoginDto dto);
}