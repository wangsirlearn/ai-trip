package com.trip.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.common.exception.BusinessException;
import com.trip.hotel.entity.Hotel;
import com.trip.hotel.mapper.HotelMapper;
import com.trip.hotel.service.HotelService;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 酒店Service实现类
 */
@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    /**
     * 分页查询酒店列表
     */
    @Override
    public List<Hotel> listHotels(String city, int page, int size) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 1);  // 只查询上架的酒店
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        wrapper.orderByDesc(Hotel::getRating);  // 按评分降序
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        return this.list(wrapper);
    }

    /**
     * 获取酒店详情
     */
    @Override
    public Hotel getHotelDetail(Long id) {
        Hotel hotel = this.getById(id);
        if (hotel == null || hotel.getStatus() == 0) {
            throw new BusinessException("酒店不存在或已下架");
        }
        return hotel;
    }
}