package com.trip.hotel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.hotel.entity.Hotel;
import java.util.List;

/**
 * 酒店Service接口
 */
public interface HotelService extends IService<Hotel> {
    
    /**
     * 分页查询酒店列表
     * @param city 城市（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 酒店列表
     */
    List<Hotel> listHotels(String city, int page, int size);
    
    /**
     * 获取酒店详情
     * @param id 酒店ID
     * @return 酒店详情
     */
    Hotel getHotelDetail(Long id);
}