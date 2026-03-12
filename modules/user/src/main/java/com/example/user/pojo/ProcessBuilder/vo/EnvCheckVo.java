package com.example.user.pojo.ProcessBuilder.vo;

import lombok.Data;

@Data
public class EnvCheckVo {
    private Boolean available;
    private String message;

    public static EnvCheckVo success(String message) {
        EnvCheckVo response = new EnvCheckVo();
        response.setAvailable(true);
        response.setMessage(message);
        return response;
    }

    public static EnvCheckVo error(String message) {
        EnvCheckVo response = new EnvCheckVo();
        response.setAvailable(false);
        response.setMessage(message);
        return response;
    }
}