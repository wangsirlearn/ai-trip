package com.trip.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.user.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    void register(String username, String password, String phone);
    User getUserInfo(Long userId);
    User getUserById(Long userId);
}