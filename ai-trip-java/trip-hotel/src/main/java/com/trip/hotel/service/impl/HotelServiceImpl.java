package com.trip.hotel.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.common.exception.BusinessException;
import com.trip.common.result.Result;
import com.trip.common.utils.RedisUtils;
import com.trip.hotel.entity.Favorite;
import com.trip.hotel.entity.Hotel;
import com.trip.hotel.entity.Room;
import com.trip.hotel.feign.OrderFeignClient;
import com.trip.hotel.mapper.FavoriteMapper;
import com.trip.hotel.mapper.HotelMapper;
import com.trip.hotel.mapper.RoomMapper;
import com.trip.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    private static final String HOTEL_LIST_CACHE_PREFIX = "hotel:list:";
    private static final long HOTEL_LIST_CACHE_TTL = 300;

    private final RoomMapper roomMapper;
    private final OrderFeignClient orderFeignClient;
    private final FavoriteMapper favoriteMapper;
    private final HotelMapper hotelMapper;
    private final RedisUtils redisUtils;

    @Override
    public List<Hotel> listHotels(String city, int page, int size) {
        String cacheKey = HOTEL_LIST_CACHE_PREFIX + city + ":" + page + ":" + size;
        
        List<Hotel> cached = getHotelListFromCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 1);
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        wrapper.orderByDesc(Hotel::getRating);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<Hotel> hotels = this.list(wrapper);
        /**
         * 解释：
         * this 指的是当前 HotelServiceImpl 实例对象
         * this.list(wrapper) 调用的是父类 ServiceImpl<HotelMapper, Hotel> 中的 list 方法
         * 继承关系：
         * 第30行：HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel>
         * MyBatis-Plus 的 ServiceImpl 基类提供了大量封装好的 CRUD 方法，包括：
         * list(Wrapper<T> wrapper) - 查询列表
         * getById(Serializable id) - 根据ID查询
         * save(T entity) - 保存
         * removeById(Serializable id) - 删除
         * 所以 this.list(wrapper) 等价于通过 hotelMapper.selectList(wrapper) 查询数据，是 MyBatis-Plus 提供的更上层的封装
         */
        
        cacheHotelList(cacheKey, hotels);
        
        return hotels;
    }
    
    private List<Hotel> getHotelListFromCache(String cacheKey) {
        try {
            String cachedJson = redisUtils.get(cacheKey);
            if (cachedJson != null) {
                return JSON.parseObject(cachedJson, new TypeReference<List<Hotel>>() {});
            }
        } catch (Exception e) {
            log.error("获取酒店列表缓存失败: " + cacheKey, e);
        }
        return null;
    }
    
    private void cacheHotelList(String cacheKey, List<Hotel> hotels) {
        try {
            String json = JSON.toJSONString(hotels);
            redisUtils.set(cacheKey, json, HOTEL_LIST_CACHE_TTL);
        } catch (Exception e) {
            log.error("缓存酒店列表失败: " + cacheKey, e);
        }
    }

    @Override
    public Hotel getHotelDetail(Long id) {
        Hotel hotel = this.getById(id);
        if (hotel == null || hotel.getStatus() == 0) {
            throw new BusinessException("酒店不存在或已下架");
        }
        return hotel;
    }

    @Override
    public Map<String, Object> getPriceCalendar(Long roomId, String startDate, String endDate) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BusinessException("房型不存在");
        }
        
        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        List<Map<String, Object>> calendar = new ArrayList<>();
        BigDecimal basePrice = room.getPrice();
        
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", date.toString());
            
            int dayOfWeek = date.getDayOfWeek().getValue();
            BigDecimal dayPrice = basePrice;

            // 周末 涨价
            if (dayOfWeek == 5 || dayOfWeek == 6) {
                dayPrice = basePrice.multiply(BigDecimal.valueOf(1.2));
            }
            
            day.put("price", dayPrice);
            day.put("inventory", room.getInventory());
            calendar.add(day);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("roomId", roomId);
        result.put("roomName", room.getName());
        result.put("calendar", calendar);
        
        return result;
    }
    
    @Override
    public Map<String, Object> bookHotel(Map<String, Object> params, String token) {
        if (params == null || !params.containsKey("hotelId") || !params.containsKey("roomId")) {
            throw new BusinessException("缺少必要参数");
        }
        
        Result<Map<String, Object>> result = orderFeignClient.createOrder(params, token);
        
        if (result.getCode() != 200) {
            throw new BusinessException(result.getMessage());
        }
        
        return result.getData();
    }

    @Override
    public Favorite getFavorite(Long userId, Long hotelId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getType, 1)
               .eq(Favorite::getTargetId, hotelId);
        return favoriteMapper.selectOne(wrapper);
    }

    @Override
    public void addFavorite(Long userId, Long hotelId) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setType(1);
        favorite.setTargetId(hotelId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(favorite);
    }

    @Override
    public void removeFavorite(Long userId, Long hotelId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getType, 1)
               .eq(Favorite::getTargetId, hotelId);
        favoriteMapper.delete(wrapper);
    }

    @Override
    public List<Hotel> getUserFavorites(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getType, 1);
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);
        
        List<Hotel> hotels = new ArrayList<>();
        for (Favorite fav : favorites) {
            Hotel hotel = hotelMapper.selectById(fav.getTargetId());
            if (hotel != null) {
                hotels.add(hotel);
            }
        }
        return hotels;
    }
}