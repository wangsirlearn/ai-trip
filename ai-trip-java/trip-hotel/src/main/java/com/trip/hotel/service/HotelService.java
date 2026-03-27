package com.trip.hotel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.hotel.entity.Favorite;
import com.trip.hotel.entity.Hotel;
import java.util.List;
import java.util.Map;

/**
 * 酒店Service接口
 */
public interface HotelService extends IService<Hotel> {
    
    List<Hotel> listHotels(String city, int page, int size);
    
    Hotel getHotelDetail(Long id);
    
    Map<String, Object> getPriceCalendar(Long roomId, String startDate, String endDate);
    
    Map<String, Object> bookHotel(Map<String, Object> params, String token);
    
    // 收藏功能
    Favorite getFavorite(Long userId, Long hotelId);
    
    void addFavorite(Long userId, Long hotelId);
    
    void removeFavorite(Long userId, Long hotelId);
    
    List<Hotel> getUserFavorites(Long userId);
}