package com.trip.merchant.controller;

import com.trip.common.annotation.RequireLogin;
import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.merchant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
@RequireLogin
public class MerchantController {

    private final MerchantService merchantService;

    /**
     * 商家入驻注册（需要登录）
     * POST /api/merchant/register
     */
    @PostMapping("/register")
    public Result<String> register(
            @RequestBody Map<String, String> params,
            @RequestHeader(value = "token", required = false) String token) {

        Long userId = JwtUtils.getUserId(token);
        
        // 检查是否已入驻
        Long existingMerchantId = merchantService.getMerchantIdByUserId(userId);
        if (existingMerchantId != null) {
            return Result.error("您已完成入驻，请勿重复申请");
        }
        
        String result = merchantService.register(
                userId,
                params.get("name"),
                params.get("phone"),
                params.get("email")
        );
        return Result.success(result);
    }

    /**
     * 获取商家信息
     * GET /api/merchant/info
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo(
            @RequestHeader(value = "token", required = false) String token) {

        Long userId = JwtUtils.getUserId(token);
        Long merchantId = merchantService.getMerchantIdByUserId(userId);
        if (merchantId == null) {
            return Result.error("您还未入驻");
        }
        
        Map<String, Object> info = merchantService.getInfo(merchantId);
        return Result.success(info);
    }

    /**
     * 获取商家订单列表
     * GET /api/merchant/orders
     */
    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "token", required = false) String token) {

        Long userId = JwtUtils.getUserId(token);
        Long merchantId = merchantService.getMerchantIdByUserId(userId);
        if (merchantId == null) {
            return Result.error("您还未入驻");
        }
        
        Map<String, Object> data = merchantService.getOrders(merchantId, token, page, size);
        return Result.success(data);
    }

    /**
     * 获取经营统计
     * GET /api/merchant/statistics
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestHeader(value = "token", required = false) String token) {

        Long userId = JwtUtils.getUserId(token);
        Long merchantId = merchantService.getMerchantIdByUserId(userId);
        if (merchantId == null) {
            return Result.error("您还未入驻");
        }
        
        Map<String, Object> stats = merchantService.getStatistics(merchantId, token);
        return Result.success(stats);
    }

    /**
     * 处理订单（确认/拒绝）
     * POST /api/merchant/order/handle
     */
    @PostMapping("/order/handle")
    public Result<String> handleOrder(
            @RequestParam String orderNo,
            @RequestParam Integer action,
            @RequestHeader(value = "token", required = false) String token) {

        // 验证入驻
        Long userId = JwtUtils.getUserId(token);
        Long merchantId = merchantService.getMerchantIdByUserId(userId);
        if (merchantId == null) {
            return Result.error("您还未入驻");
        }
        
        String result = merchantService.handleOrder(orderNo, action, merchantId, token);
        return Result.success(result);
    }
}