package com.trip.hotel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.hotel.entity.Hotel;
import com.trip.hotel.entity.Room;
import com.trip.hotel.mapper.HotelMapper;
import com.trip.hotel.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 酒店模块Controller
 * 处理酒店相关的HTTP请求
 */
@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
public class HotelController {

    private final HotelMapper hotelMapper;
    private final RoomMapper roomMapper;

    /**
     * 获取酒店列表
     * 支持按城市筛选、分页
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 1);  // 只查询上架的酒店
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        wrapper.orderByDesc(Hotel::getRating);
        
        // 计算偏移量
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<Hotel> list = hotelMapper.selectList(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 获取酒店详情
     */
    @GetMapping("/{id}")
    public Result<Hotel> getDetail(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null || hotel.getStatus() == 0) {
            return Result.error("酒店不存在或已下架");
        }
        return Result.success(hotel);
    }

    /**
     * 获取酒店房型列表
     */
    @GetMapping("/{id}/rooms")
    public Result<List<Room>> getRooms(@PathVariable Long id) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHotelId, id);
        wrapper.gt(Room::getInventory, 0);  // 只显示有库存的房型
        List<Room> rooms = roomMapper.selectList(wrapper);
        return Result.success(rooms);
    }

    /**
     * 获取房型详情
     */
    @GetMapping("/room/{id}")
    public Result<Room> getRoomDetail(@PathVariable Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            return Result.error("房型不存在");
        }
        return Result.success(room);
    }

    /**
     * 价格日历查询
     * 查询某房型在某日期范围内的价格
     */
    @GetMapping("/price/calendar")
    public Result<Map<String, Object>> getPriceCalendar(
            @RequestParam Long roomId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        // 简化实现：返回房型基本信息
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            return Result.error("房型不存在");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("roomId", roomId);
        data.put("price", room.getPrice());
        data.put("inventory", room.getInventory());
        
        return Result.success(data);
    }
}