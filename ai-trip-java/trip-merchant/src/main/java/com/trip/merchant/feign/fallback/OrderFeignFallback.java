package com.trip.merchant.feign.fallback;

import com.trip.common.result.Result;
import com.trip.merchant.feign.OrderFeignClient;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderFeignFallback implements OrderFeignClient {


    @Override
    public Result<Map<String, Object>> getMerchantOrders(Long merchantId, Integer status, int page, int size, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<Map<String, Object>> getOrderDetail(String orderNo, String token) {
        return Result.error("订单服务不可用");
    }



    @Override
    public Result<String> confirmOrder(String orderNo, String token) {
        return Result.error("订单服务不可用");
    }

    @Override
    public Result<String> cancelOrder(String orderNo, String token) {
        return Result.error("订单服务不可用");
    }
}