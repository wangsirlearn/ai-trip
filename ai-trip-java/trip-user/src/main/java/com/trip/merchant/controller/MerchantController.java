package com.trip.merchant.controller;

import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> params) {
        return Result.success("入驻申请已提交，请等待审核");
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("id", 1);
        info.put("name", "测试商家");
        info.put("status", 1);
        return Result.success(info);
    }

    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Map<String, Object>> list = new ArrayList<>();
        
        Map<String, Object> order = new HashMap<>();
        order.put("orderNo", "ORD123456");
        order.put("targetName", "上海外滩酒店");
        order.put("totalAmount", 888);
        order.put("status", 1);
        order.put("createTime", "2026-03-26 10:00:00");
        list.add(order);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", 1);
        
        return Result.success(data);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", 56800);
        stats.put("totalOrders", 68);
        stats.put("totalSales", 156800);
        stats.put("avgRating", 4.8);
        stats.put("todayOrders", 5);
        stats.put("todayRevenue", 3200);
        
        return Result.success(stats);
    }

    @PostMapping("/order/handle")
    public Result<String> handleOrder(
            @RequestParam String orderNo,
            @RequestParam Integer action) {
        if (action == 1) {
            return Result.success("订单已确认");
        } else {
            return Result.success("订单已拒绝");
        }
    }
}
