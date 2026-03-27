package com.trip.scenic.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.scenic.entity.Scenic;
import com.trip.scenic.mapper.ScenicMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 景点模块Controller
 */
@RestController
@RequestMapping("/api/scenic")
@RequiredArgsConstructor
public class ScenicController {

    private final ScenicMapper scenicMapper;

    /**
     * 获取景点列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        LambdaQueryWrapper<Scenic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scenic::getStatus, 1);
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Scenic::getCity, city);
        }
        wrapper.orderByDesc(Scenic::getRating);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<Scenic> list = scenicMapper.selectList(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 获取景点详情
     */
    @GetMapping("/{id}")
    public Result<Scenic> getDetail(@PathVariable Long id) {
        Scenic scenic = scenicMapper.selectById(id);
        if (scenic == null || scenic.getStatus() == 0) {
            return Result.error("景点不存在或已下架");
        }
        return Result.success(scenic);
    }

    /**
     * 预订门票（生成验票码）
     */
    @PostMapping("/book")
    public Result<Map<String, String>> book(@RequestParam Long scenicId) {
        Scenic scenic = scenicMapper.selectById(scenicId);
        if (scenic == null || scenic.getStatus() == 0) {
            return Result.error("景点不存在或已下架");
        }
        
        // 生成验票码（简化：UUID前8位）
        String verifyCode = UUID.randomUUID().toString().substring(0, 8);
        
        Map<String, String> data = new HashMap<>();
        data.put("verifyCode", verifyCode);
        data.put("scenicName", scenic.getName());
        data.put("price", scenic.getTicketPrice().toString());
        
        return Result.success(data);
    }

    /**
     * 验票接口
     */
    @GetMapping("/verify/{code}")
    public Result<String> verify(@PathVariable String code) {
        // 简化实现：直接返回成功
        // 实际应该查询订单表验证验票码
        return Result.success("验票成功");
    }
}