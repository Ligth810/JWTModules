package com.example.auth.service;

import com.example.auth.dto.PasswordLoginDto;
import com.example.auth.dto.SimpleLoginDto;
import com.example.common.core.domain.R;

public interface AuthService {

    /**
     * @description 用户登录
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    R<String> passwordLogin(PasswordLoginDto dto);

    /**
     * @description 简单登录
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    R<String> simpleLogin(SimpleLoginDto dto);
}