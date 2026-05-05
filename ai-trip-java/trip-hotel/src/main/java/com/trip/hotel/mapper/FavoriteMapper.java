package com.trip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.trip.hotel.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}