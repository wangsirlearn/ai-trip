package com.trip.hotel.feign;

import com.trip.common.result.Result;
import com.trip.hotel.feign.fallback.OrderFeignFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * configuration = FeignClientConfig.class 会让Spring自动将这个配置类中的所有@Bean方法注册为Feign的组件。
 * 工作原理图
 * OrderFeignClient.createOrder()
 *        ↓
 * Spring扫描@Configuration类 (FeignClientConfig)
 *        ↓
 * 发现2个@Bean方法
 *   ├── feignRequestInterceptor() → 添加到Feign拦截器链
 *   └── retryer() → 设置重试策略
 *        ↓
 * Feign执行HTTP调用时自动使用
 */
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
    Result<String> payOrder(@RequestParam("orderNo") String orderNo, @RequestHeader("token") String token);

    @PostMapping("/api/order/cancel")
    Result<String> cancelOrder(@RequestParam("orderNo") String orderNo, @RequestHeader("token") String token);

    @GetMapping("/api/order/{id}")
    Result<Map<String, Object>> getOrderDetail(@PathVariable("id") Long id, @RequestHeader("token") String token);
}