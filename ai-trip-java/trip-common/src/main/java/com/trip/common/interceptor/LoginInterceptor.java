package com.trip.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trip.common.annotation.RequireLogin;
import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, 
                          HttpServletResponse response, 
                          Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean needLogin = false;
        Class<?> handlerClass = handlerMethod.getBeanType();
        if (handlerClass.isAnnotationPresent(RequireLogin.class)) {
            needLogin = true;
        }
        if (handlerMethod.hasMethodAnnotation(RequireLogin.class)) {
            needLogin = true;
        }

        if (!needLogin) {
            return true;
        }

        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            writeError(response, 401, "请先登录");
            return false;
        }

        try {
            JwtUtils.getUserId(token);
        } catch (Exception e) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(code, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}