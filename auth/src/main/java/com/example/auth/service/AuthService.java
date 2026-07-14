package com.example.auth.service;

import com.example.auth.Dto.PasswordLoginDto;
import com.example.auth.Dto.SimpleLoginDto;
import com.example.common.domain.R;
import jakarta.servlet.http.HttpServletResponse;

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