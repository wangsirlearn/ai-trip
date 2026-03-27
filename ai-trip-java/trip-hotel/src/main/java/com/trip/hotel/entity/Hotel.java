package com.trip.hotel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 酒店实体类
 * 对应数据库hotel表
 */
@Data
@TableName("hotel")
public class Hotel {
    /** 酒店ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 酒店名称 */
    private String name;
    /** 酒店地址 */
    private String address;
    /** 所在城市 */
    private String city;
    /** 所在区域 */
    private String district;
    /** 纬度 */
    private BigDecimal latitude;
    /** 经度 */
    private BigDecimal longitude;
    /** 星级 1-5 */
    private Integer star;
    /** 评分 0-5 */
    private BigDecimal rating;
    /** 设施 JSON格式：["早餐","停车","WiFi"] */
    private String facilities;
    /** 图片列表 JSON格式 */
    private String images;
    /** 商家ID */
    private Long merchantId;
    /** 状态 0=下架 1=上架 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}