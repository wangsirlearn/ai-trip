package com.trip.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("user")
@Data
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String avatar;
    private Integer role;
    private Integer vipLevel;
    private LocalDateTime vipExpireTime;
    private Integer points;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public String getUsername() { return username; }
//    public void setUsername(String username) { this.username = username; }
//    public String getPassword() { return password; }
//    public void setPassword(String password) { this.password = password; }
//    public String getPhone() { return phone; }
//    public void setPhone(String phone) { this.phone = phone; }
//    public String getEmail() { return email; }
//    public void setEmail(String email) { this.email = email; }
//    public String getAvatar() { return avatar; }
//    public void setAvatar(String avatar) { this.avatar = avatar; }
//    public Integer getRole() { return role; }
//    public void setRole(Integer role) { this.role = role; }
//    public Integer getVipLevel() { return vipLevel; }
//    public void setVipLevel(Integer vipLevel) { this.vipLevel = vipLevel; }
//    public LocalDateTime getVipExpireTime() { return vipExpireTime; }
//    public void setVipExpireTime(LocalDateTime vipExpireTime) { this.vipExpireTime = vipExpireTime; }
//    public Integer getPoints() { return points; }
//    public void setPoints(Integer points) { this.points = points; }
//    public LocalDateTime getCreateTime() { return createTime; }
//    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
//    public LocalDateTime getUpdateTime() { return updateTime; }
//    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
