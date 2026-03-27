package com.trip.scenic.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.scenic.entity.Scenic;
import com.trip.scenic.entity.ScenicFlashSale;
import com.trip.scenic.service.ScenicFlashSaleService;
import com.trip.scenic.service.ScenicService;
import com.trip.user.entity.User;
import com.trip.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scenic")
@RequiredArgsConstructor
public class ScenicController {

    private final ScenicService scenicService;
    private final ScenicFlashSaleService flashSaleService;
    private final UserService userService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Scenic> list = scenicService.listScenics(city, page, size);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<Scenic> getDetail(@PathVariable Long id) {
        Scenic scenic = scenicService.getScenicDetail(id);
        return Result.success(scenic);
    }

    @PostMapping("/book")
    @SentinelResource(value = "/scenic/book", blockHandler = "bookBlock")
    public Result<Map<String, Object>> book(@RequestParam Long scenicId) {
        Map<String, Object> data = scenicService.bookTicket(scenicId);
        return Result.success(data);
    }

    @GetMapping("/verify/{code}")
    public Result<String> verify(@PathVariable String code) {
        String result = scenicService.verifyTicket(code);
        return Result.success(result);
    }

    @GetMapping("/flash/sales")
    @SentinelResource(value = "flashSales", blockHandler = "flashSalesBlock")
    public Result<List<ScenicFlashSale>> getFlashSales() {
        List<ScenicFlashSale> sales = flashSaleService.getActiveFlashSales();
        return Result.success(sales);
    }

    @GetMapping("/flash/{id}")
    public Result<Map<String, Object>> getFlashSaleDetail(@PathVariable Long id) {
        Map<String, Object> detail = flashSaleService.getFlashSaleDetailByScenicId(id);
        if (detail == null) {
            return Result.error("暂无秒杀活动");
        }
        return Result.success(detail);
    }

    @PostMapping("/flash/seckill")
    @SentinelResource(value = "seckill", blockHandler = "seckillBlock")
    public Result<Map<String, Object>> seckill(
            @RequestParam Long flashSaleId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestHeader(value = "token", required = false) String token) {
        
        Long userId = null;
        Integer userVipLevel = 0;
        if (token != null && !token.isEmpty()) {
            try {
                userId = JwtUtils.getUserId(token);
                User user = userService.getUserById(userId);
                userVipLevel = user != null && user.getVipLevel() != null ? user.getVipLevel() : 0;
            } catch (Exception e) {
                return Result.error("请先登录");
            }
        }
        
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        // 传入token，用于创建订单时验证用户身份
        Map<String, Object> result = flashSaleService.seckill(flashSaleId, userId, userVipLevel, quantity, token);
        return Result.success(result);
    }

    @PostMapping("/flash/order/pay")
    public Result<String> payFlashSaleOrder(@RequestParam String orderNo) {
        flashSaleService.payFlashSaleOrder(orderNo);
        return Result.success("支付成功");
    }

    @PostMapping("/flash/order/cancel")
    public Result<String> cancelFlashSaleOrder(@RequestParam String orderNo) {
        flashSaleService.cancelFlashSaleOrder(orderNo);
        return Result.success("取消成功");
    }

    @GetMapping("/flash/orders")
    public Result<Map<String, Object>> getUserFlashSaleOrders(
            @RequestHeader(value = "token", required = false) String token) {
        
        if (token == null || token.isEmpty()) {
            return Result.error("请先登录");
        }
        
        Long userId = JwtUtils.getUserId(token);
        Map<String, Object> orders = flashSaleService.getUserFlashSaleOrders(userId);
        return Result.success(orders);
    }

    public Result<List<ScenicFlashSale>> flashSalesBlock(Exception e) {
        return Result.error(429, "活动太火爆了，请稍后重试");
    }

    public Result<Map<String, Object>> seckillBlock(Exception e) {
        return Result.error(429, "秒杀太火爆了，请稍后重试");
    }
    
    /**
     * 景点列表限流降级
     */
    public Result<Map<String, Object>> listBlock(String city, int page, int size, BlockException e) {
        return Result.error(429, "查询繁忙，请稍后重试");
    }
    
    /**
     * 景点预订限流降级
     */
    public Result<Map<String, Object>> bookBlock(Long scenicId, BlockException e) {
        return Result.error(429, "预订繁忙，请稍后重试");
    }
}