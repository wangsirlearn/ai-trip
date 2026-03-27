package com.trip.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchant")
public class Merchant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Integer status;
    private BigDecimal totalRevenue;
    private Integer totalOrders;
    private BigDecimal avgRating;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}