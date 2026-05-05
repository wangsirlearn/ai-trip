package com.trip.merchant.feign;

import com.trip.common.result.Result;
import com.trip.merchant.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "trip-order", fallback = OrderFeignFallback.class)
public interface OrderFeignClient {


    /**
     * 根据商家ID获取订单列表
     * 商家查询自己的订单
     */
    @GetMapping("/api/order/merchant/list")
    Result<Map<String, Object>> getMerchantOrders(
            @RequestParam(value = "merchantId") Long merchantId,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestHeader("token") String token);

    /**
     * 获取订单详情
     */
    @GetMapping("/api/order/detail")
    Result<Map<String, Object>> getOrderDetail(
            @RequestParam("orderNo") String orderNo,
            @RequestHeader("token") String token);

    /**
     * 确认订单
     */
    @PostMapping("/api/order/confirm")
    Result<String> confirmOrder(@RequestParam("orderNo") String orderNo, @RequestHeader("token") String token);

    /**
     * 拒绝/取消订单
     */
    @PostMapping("/api/order/cancel")
    Result<String> cancelOrder(@RequestParam("orderNo") String orderNo, @RequestHeader("token") String token);
}