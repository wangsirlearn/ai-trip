package com.trip.scenic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("flash_sale_order")
public class FlashSaleOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long flashSaleId;
    
    private Long userId;
    
    private Integer userVipLevel;
    
    private Long scenicId;
    
    private String scenicName;
    
    private Integer quantity;
    
    private BigDecimal price;
    
    private String orderNo;
    
    private Integer status;
    
    private LocalDateTime payTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}