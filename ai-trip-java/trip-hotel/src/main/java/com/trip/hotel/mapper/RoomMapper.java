package com.trip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.hotel.entity.Room;
import org.apache.ibatis.annotations.Mapper;

/**
 * 房型Mapper接口
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {
}