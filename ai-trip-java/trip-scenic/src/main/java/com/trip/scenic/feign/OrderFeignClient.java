package com.trip.scenic.feign;

import com.trip.common.result.Result;
import com.trip.scenic.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "trip-order", fallback = OrderFeignFallback.class, configuration = FeignClientConfig.class)
public interface OrderFeignClient {

    @PostMapping("/api/order/create")
    Result<Map<String, Object>> createOrder(@RequestBody Map<String, Object> params, @RequestHeader("token") String token);

    @GetMapping("/api/order/list")
    Result<Map<String, Object>> getOrderList(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestHeader("token") String token);

    @PostMapping("/api/order/pay")
    Result<String> payOrder(@RequestParam("orderNo") String orderNo);

    @PostMapping("/api/order/cancel")
    Result<String> cancelOrder(@RequestParam("orderNo") String orderNo);

    @GetMapping("/api/order/{id}")
    Result<Map<String, Object>> getOrderDetail(@PathVariable("id") Long id);
}