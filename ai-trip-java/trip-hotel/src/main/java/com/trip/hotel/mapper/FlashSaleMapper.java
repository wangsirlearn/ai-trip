package com.trip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.hotel.entity.FlashSale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface FlashSaleMapper extends BaseMapper<FlashSale> {
    
    @Update("UPDATE flash_sale SET remaining_inventory = remaining_inventory - 1 WHERE id = #{id} AND remaining_inventory > 0")
    int decrementInventory(@Param("id") Long id);
}