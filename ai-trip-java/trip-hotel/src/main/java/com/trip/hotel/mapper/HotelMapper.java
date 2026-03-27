package com.trip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.hotel.entity.Hotel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 酒店Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 */
@Mapper
public interface HotelMapper extends BaseMapper<Hotel> {
}