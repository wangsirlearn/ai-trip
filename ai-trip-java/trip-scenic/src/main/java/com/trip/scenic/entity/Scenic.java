package com.trip.scenic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景点实体类
 * 对应数据库scenic表
 */
@Data
@TableName("scenic")
public class Scenic {
    /** 景点ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 景点名称 */
    private String name;
    /** 所在城市 */
    private String city;
    /** 地址 */
    private String address;
    /** 级别（5A/4A/3A） */
    private String level;
    /** 简介 */
    private String description;
    /** 开放时间 */
    private String openingHours;
    /** 评分 */
    private BigDecimal rating;
    /** 图片列表JSON */
    private String images;
    /** 门票价格 */
    private BigDecimal ticketPrice;
    /** 商家ID */
    private Long merchantId;
    /** 状态 0=下架 1=上架 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}