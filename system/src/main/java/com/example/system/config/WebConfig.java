package com.example.system.config;

import com.example.system.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//注册拦截器
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //开放接口
        registry.addInterceptor(loginInterceptor).excludePathPatterns(
                "/auth/**",
                "/user/register",
                "/circleCaptcha/*",
                "/lineCaptcha/*",
                "/shearCaptcha/*",
                "/captcha/**",
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/webjars/**",
                "/doc.html",
                "/swagger-resources/**",
                "/v2/api-docs/**",
                "/api/**",
                "/email/**",
                "/favicon.ico",
                "/index.html");
    }
}
