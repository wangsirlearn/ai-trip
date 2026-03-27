package com.trip.hotel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.hotel.entity.Hotel;
import com.trip.hotel.entity.Room;
import com.trip.hotel.mapper.HotelMapper;
import com.trip.hotel.mapper.RoomMapper;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {

    private final HotelMapper hotelMapper;
    private final RoomMapper roomMapper;

    public HotelController(HotelMapper hotelMapper, RoomMapper roomMapper) {
        this.hotelMapper = hotelMapper;
        this.roomMapper = roomMapper;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 1);
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Hotel::getCity, city);
        }
        wrapper.orderByDesc(Hotel::getRating);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<Hotel> list = hotelMapper.selectList(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<Hotel> getDetail(@PathVariable Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        if (hotel == null || hotel.getStatus() == 0) {
            return Result.error("酒店不存在或已下架");
        }
        return Result.success(hotel);
    }

    @GetMapping("/{id}/rooms")
    public Result<List<Room>> getRooms(@PathVariable Long id) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHotelId, id);
        wrapper.gt(Room::getInventory, 0);
        List<Room> rooms = roomMapper.selectList(wrapper);
        return Result.success(rooms);
    }

    @GetMapping("/room/{id}")
    public Result<Room> getRoomDetail(@PathVariable Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            return Result.error("房型不存在");
        }
        return Result.success(room);
    }

    @GetMapping("/price/calendar")
    public Result<Map<String, Object>> getPriceCalendar(
            @RequestParam Long roomId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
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
