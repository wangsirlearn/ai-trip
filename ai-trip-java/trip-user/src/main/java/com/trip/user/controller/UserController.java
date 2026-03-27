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
 * =============================================================================
 * 用户模块Controller - 处理用户相关的HTTP请求
 * =============================================================================
 * 
 * 功能说明：
 *   1. 用户注册 - 支持用户名、密码、手机号注册
 *   2. 用户登录 - 返回用户信息和JWT Token
 *   3. 获取用户信息 - 根据Token获取当前用户信息
 * 
 * 接口列表：
 *   POST /api/user/register  - 用户注册
 *   POST /api/user/login   - 用户登录
 *   GET  /api/user/info    - 获取用户信息（需认证）
 * 
 * 请求头说明：
 *   token - JWT Token（获取用户信息时需要）
 * 
 * 返回格式：
 *   {
 *     "code": 200,
 *     "message": "success",
 *     "data": {}
 *   }
 * =============================================================================
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录接口
     * 
     * 说明：验证用户名密码，生成JWT Token
     * 
     * @param dto 登录请求体 {username, password}
     * @return 用户信息 + JWT Token
     * 
     * 请求示例：
     * POST /api/user/login
     * Content-Type: application/json
     * {"username": "test", "password": "123456"}
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {
     *     "user": {"id": 1, "username": "test", "phone": "13800138000"},
     *     "token": "eyJhbGciOiJIUzI1NiJ9..."
     *   }
     * }
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        User user = userService.login(dto.getUsername(), dto.getPassword());
        String token = JwtUtils.createToken(user.getId(), user.getUsername());
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.success(data);
    }

    /**
     * 用户注册接口
     * 
     * 说明：创建新用户账号
     * 
     * @param dto 注册请求体 {username, password, phone}
     * @return 注册结果
     * 
     * 请求示例：
     * POST /api/user/register
     * Content-Type: application/json
     * {"username": "test", "password": "123456", "phone": "13800138000"}
     * 
     * 返回示例：
     * {"code": 200, "message": "注册成功", "data": null}
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody LoginDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getPhone());
        return Result.success("注册成功");
    }

    /**
     * 获取当前用户信息
     * 
     * 说明：从请求头Token解析用户ID，查询用户信息
     * 
     * @param request HTTP请求，需包含Header: token
     * @return 用户详细信息
     * 
     * 请求示例：
     * GET /api/user/info
     * Header: token: eyJhbGciOiJIUzI1NiJ9...
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {"id": 1, "username": "test", "phone": "13800138000", "role": 0}
     * }
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            return Result.error(401, "请先登录");
        }
        try {
            Long userId = JwtUtils.getUserId(token);
            String username = JwtUtils.getUsername(token);
            
            User user = userService.getUserInfo(userId);
            // 确保用户名与Token中一致
            user.setUsername(username);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(401, "登录已过期，请重新登录");
        }
    }
}