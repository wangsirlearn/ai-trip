package com.trip.order.controller;

import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.order.entity.Order;
import com.trip.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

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
        
        Order order = orderService.createOrder(userId, type, targetId, targetName, 
                java.time.LocalDate.parse(checkInDate), nights, totalAmount);
        return Result.success(order);
    }

    /**
     * 获取订单列表
     * 使用用户ID查询该用户的所有订单
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        List<Order> list = orderService.listUserOrders(userId, status, page, size);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay")
    public Result<String> pay(@RequestParam String orderNo, HttpServletRequest request) {
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        orderService.payOrder(orderNo, userId);
        return Result.success("支付成功");
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public Result<String> cancel(@RequestParam String orderNo, HttpServletRequest request) {
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        orderService.cancelOrder(orderNo, userId);
        return Result.success("取消成功");
    }

    /**
     * 确认订单（商家确认订单）
     * 商家确认订单后，订单状态变为已使用
     */
    @PostMapping("/confirm")
    public Result<String> confirm(@RequestParam String orderNo, HttpServletRequest request) {
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        orderService.confirmOrder(orderNo, userId);
        return Result.success("确认成功");
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> getDetail(@PathVariable Long id, HttpServletRequest request) {
        String token = request.getHeader("token");
        Long userId = JwtUtils.getUserId(token);
        
        Order order = orderService.getOrderDetail(id, userId);
        return Result.success(order);
    }

    /**
     * 商家获取自己的订单列表
     * 按商家ID查询该商家的所有订单
     */
    @GetMapping("/merchant/list")
    public Result<Map<String, Object>> getMerchantOrders(
            @RequestParam Long merchantId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Order> list = orderService.listMerchantOrders(merchantId, status, page, size);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }
}