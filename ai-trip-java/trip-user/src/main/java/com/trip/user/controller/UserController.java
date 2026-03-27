package com.trip.user.controller;

import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.user.dto.LoginDTO;
import com.trip.user.entity.User;
import com.trip.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户模块Controller
 * 处理用户相关的HTTP请求
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录接口
     * 接收用户名密码，返回用户信息和Token
     * @param dto 登录请求体
     * @return 用户信息 + JWT Token
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        // 调用Service处理登录逻辑
        User user = userService.login(dto.getUsername(), dto.getPassword());
        // 生成Token
        String token = JwtUtils.createToken(user.getId(), user.getUsername());
        // 封装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.success(data);
    }

    /**
     * 用户注册接口
     * @param dto 注册请求体（包含用户名、密码、手机号）
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody LoginDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getPhone());
        return Result.success("注册成功");
    }

    /**
     * 获取当前用户信息
     * 从请求头中获取Token，解析出用户ID，查询用户信息
     * @param request HTTP请求对象
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        // 从请求头获取Token
        String token = request.getHeader("token");
        // 解析Token获取用户ID
        Long userId = JwtUtils.getUserId(token);
        // 查询用户信息
        User user = userService.getUserInfo(userId);
        return Result.success(user);
    }
}