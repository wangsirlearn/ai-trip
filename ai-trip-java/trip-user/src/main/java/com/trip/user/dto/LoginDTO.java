package com.trip.user.dto;

import lombok.Data;

/**
 * 登录/注册请求DTO
 * 用于接收用户登录或注册时的请求参数
 */
@Data
public class LoginDTO {
    /** 用户名（登录账号） */
    private String username;
    /** 密码 */
    private String password;
    /** 手机号（注册时使用） */
    private String phone;
}

@Data
class RegisterDTO {
    private String username;
    private String password;
    private String phone;
}