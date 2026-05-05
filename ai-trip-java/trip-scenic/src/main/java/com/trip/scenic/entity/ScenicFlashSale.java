package com.trip.scenic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("scenic_flash_sale")
public class ScenicFlashSale {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long scenicId;
    
    private String scenicName;
    
    private String city;
    
    private BigDecimal originalPrice;
    
    private BigDecimal salePrice;
    
    private Integer totalInventory;
    
    private Integer remainingInventory;
    
    private Integer vipOnly;
    
    private Integer vipMinLevel;
    
    private Integer vipInventory;
    
    private Integer vipRemainingInventory;
    
    private Integer limitPerUser;
    
    private Integer vipLimitPerUser;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}