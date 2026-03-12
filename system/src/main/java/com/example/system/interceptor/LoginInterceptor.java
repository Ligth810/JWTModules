package com.example.system.interceptor;

import com.example.common.domain.Result;
import com.example.common.jwt.JwtUtil;
import com.example.common.utils.ThreadLocalUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //令牌验证
        String token = request.getHeader("Authorization");

        // 验证token是否存在
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");

            Result<Object> result = Result.error("您尚未登录，无法访问资源！");
            response.getWriter().write(mapper.writeValueAsString(result));
            return false;
        }

        //验证token
        try {
            //从redis中获取相同的token
            ValueOperations<String, String> operations = stringRedisTemplate.opsForValue();
            String redisToken = operations.get(token);

            if (redisToken == null) {
                //token失效
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");

                Result<Object> result = Result.error("登录已过期，请重新登录");
                response.getWriter().write(mapper.writeValueAsString(result));
                return false;
            }

            Map<String, Object> claims = JwtUtil.parseToken(token);
            //把claims存储到ThreadLocal中
            ThreadLocalUtil.set(claims);
            //放行
            return true;

        } catch (Exception e) {
            //token解析失败或其他异常
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");

            Result<Object> result = Result.error("无效的令牌，请重新登录");
            response.getWriter().write(mapper.writeValueAsString(result));
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //从ThreadLocal中移除claims
        ThreadLocalUtil.remove();
    }
}
