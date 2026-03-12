package com.example.auth.service;

import com.example.auth.pojo.user.Dto.PasswordLoginDto;
import com.example.common.domain.Result;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    /**
     * @description 用户登录
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param dto
     */
    Result<String> passwordLogin(PasswordLoginDto dto);

    /**
     *@Description 获取线段干扰的验证码（图片流方式）
     *@param response HttpServletResponse，用于输出图片流
     *@author 黄家力
     *@date 2025/12/30 11:11
     */
    void getLineCaptchaStream(HttpServletResponse response);
}