package com.trip.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.order.entity.Order;
import com.trip.order.mapper.OrderMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单模块Controller
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderMapper orderMapper;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<Order> create(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        Integer type = (Integer) params.get("type");
        Long targetId = ((Number) params.get("targetId")).longValue();
        String targetName = (String) params.get("targetName");
        String checkInDate = (String) params.get("checkInDate");
        Integer nights = (Integer) params.get("nights");
        java.math.BigDecimal totalAmount = new java.math.BigDecimal(params.get("totalAmount").toString());
        
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setType(type);
        order.setTargetId(targetId);
        order.setTargetName(targetName);
        order.setCheckInDate(java.time.LocalDate.parse(checkInDate));
        order.setNights(nights);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setCreateTime(java.time.LocalDateTime.now());
        
        orderMapper.insert(order);
        return Result.success(order);
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        List<Order> list = orderMapper.selectList(wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 支付订单（模拟）
     */
    @PostMapping("/pay")
    public Result<String> pay(@RequestParam String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (order.getStatus() != 0) {
            return Result.error("订单状态异常");
        }
        
        order.setStatus(1);
        order.setPayTime(java.time.LocalDateTime.now());
        orderMapper.updateById(order);
        
        return Result.success("支付成功");
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public Result<String> cancel(@RequestParam String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (order.getStatus() != 0) {
            return Result.error("只有待支付的订单可以取消");
        }
        
        order.setStatus(3);
        orderMapper.updateById(order);
        
        return Result.success("取消成功");
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> getDetail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }
}