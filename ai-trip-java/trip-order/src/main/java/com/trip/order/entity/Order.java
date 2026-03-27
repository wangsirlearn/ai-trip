package com.trip.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 对应数据库orders表
 */
@Data
@TableName("orders")
public class Order {
    /** 订单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 订单编号（唯一） */
    private String orderNo;
    /** 用户ID（下单用户） */
    private Long userId;
    /** 商家ID（订单所属商家） */
    private Long merchantId;
    /** 业务类型 1=酒店 2=景点 */
    private Integer type;
    /** 目标ID（酒店ID或景点ID） */
    private Long targetId;
    /** 目标名称 */
    private String targetName;
    /** 入住/游玩日期 */
    private LocalDate checkInDate;
    /** 入住晚数 */
    private Integer nights;
    /** 总金额 */
    private BigDecimal totalAmount;
    /** 状态 0=待支付 1=已支付 2=已使用 3=已取消 4=退款 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 支付时间 */
    private LocalDateTime payTime;
    /** 使用时间 */
    private LocalDateTime useTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}