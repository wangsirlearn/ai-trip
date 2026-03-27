package com.trip.hotel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房型实体类
 * 对应数据库room表
 */
@Data
@TableName("room")
public class Room {
    /** 房型ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 酒店ID */
    private Long hotelId;
    /** 房型名称（如：豪华大床房） */
    private String name;
    /** 面积（平方米） */
    private Integer area;
    /** 床型（大床/双床） */
    private String bedType;
    /** 最大入住人数 */
    private Integer maxOccupancy;
    /** 价格（元/晚） */
    private BigDecimal price;
    /** 库存数量 */
    private Integer inventory;
    /** 图片列表JSON */
    private String images;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}