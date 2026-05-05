package com.trip.hotel.feign.fallback;

import com.trip.common.result.Result;
import com.trip.hotel.feign.OrderFeignClient;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderFeignFallback implements OrderFeignClient {



    @Override
    public Result<Map<String, Object>> createOrder(Map<String, Object> params, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<Map<String, Object>> getOrderList(Integer status, int page, int size, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<String> payOrder(String orderNo, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<String> cancelOrder(String orderNo, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<Map<String, Object>> getOrderDetail(Long id, String token) {
        return Result.error("订单服务不可用");
    }
}