package com.trip.merchant.controller;

import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 商家模块Controller
 * 提供商家入驻、房源管理、订单处理、数据统计等功能
 */
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    /**
     * 商家入驻（注册商家账号）
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> params) {
        // 简化实现：返回成功
        // 实际需要创建商家用户、审核流程
        return Result.success("入驻申请已提交，请等待审核");
    }

    /**
     * 获取商家信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("id", 1);
        info.put("name", "测试商家");
        info.put("status", 1);  // 1=审核通过
        return Result.success(info);
    }

    /**
     * 获取商家订单列表
     */
    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        // 简化：返回模拟订单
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

    /**
     * 商家数据统计
     * 营收、订单量、评分等
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", 56800);     // 总营收
        stats.put("totalOrders", 68);         // 总订单
        stats.put("totalSales", 156800);     // 销售额
        stats.put("avgRating", 4.8);         // 平均评分
        stats.put("todayOrders", 5);        // 今日订单
        stats.put("todayRevenue", 3200);    // 今日营收
        
        return Result.success(stats);
    }

    /**
     * 处理订单（确认/拒绝）
     */
    @PostMapping("/order/handle")
    public Result<String> handleOrder(
            @RequestParam String orderNo,
            @RequestParam Integer action) {
        // action: 1=确认 2=拒绝
        if (action == 1) {
            return Result.success("订单已确认");
        } else {
            return Result.success("订单已拒绝");
        }
    }
}