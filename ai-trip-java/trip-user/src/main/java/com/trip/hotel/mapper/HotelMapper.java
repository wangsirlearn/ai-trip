package com.trip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.hotel.entity.Hotel;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HotelMapper extends BaseMapper<Hotel> {
}
