package com.trip.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.common.utils.RedisUtils;
import com.trip.hotel.entity.FlashSale;
import com.trip.hotel.feign.OrderFeignClient;
import com.trip.hotel.mapper.FlashSaleMapper;
import com.trip.hotel.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class FlashSaleServiceImpl implements FlashSaleService {

    private static final String SECKILL_LOCK_PREFIX = "seckill:lock:";
    private static final String SECKILL_INVENTORY_PREFIX = "seckill:inventory:";
    private static final String SECKILL_ORDER_PREFIX = "seckill:order:";

    private final FlashSaleMapper flashSaleMapper;
    private final RedisUtils redisUtils;
    private final OrderFeignClient orderFeignClient;

    @Override
    public List<FlashSale> getActiveList() {
        LambdaQueryWrapper<FlashSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlashSale::getStatus, 1);
        wrapper.le(FlashSale::getStartTime, LocalDateTime.now());
        wrapper.ge(FlashSale::getEndTime, LocalDateTime.now());
        wrapper.eq(FlashSale::getRemainingInventory, 0);
        return flashSaleMapper.selectList(wrapper);
    }

    @Override
    public FlashSale getDetail(Long id) {
        return flashSaleMapper.selectById(id);
    }

    @Override
    public String seckill(Long id, Long userId) {
        FlashSale flashSale = flashSaleMapper.selectById(id);
        if (flashSale == null) {
            return "秒杀活动不存在";
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(flashSale.getStartTime())) {
            return "秒杀活动尚未开始";
        }
        if (now.isAfter(flashSale.getEndTime())) {
            return "秒杀活动已结束";
        }
        if (flashSale.getRemainingInventory() <= 0) {
            return "已售罄";
        }
        
        String lockKey = SECKILL_LOCK_PREFIX + id + ":" + userId;
        
        if (!redisUtils.tryLock(lockKey, 10)) {
            return "请勿重复提交";
        }
        
        try {
            String inventoryKey = SECKILL_INVENTORY_PREFIX + id;
            String orderKey = SECKILL_ORDER_PREFIX + id + ":" + userId;
            
            if (redisUtils.exists(orderKey)) {
                return "您已抢购过该商品";
            }
            
            Long remain = redisUtils.increment(inventoryKey, -1);
            if (remain == null || remain < 0) {
                redisUtils.increment(inventoryKey, 1);
                return "已售罄";
            }
            
            // 记录用户购买
            redisUtils.set(orderKey, "1", 3600);
            
            // 调用订单服务创建正式订单
            Map<String, Object> orderParams = new HashMap<>();
            orderParams.put("type", 1);  // 1=酒店
            orderParams.put("targetId", flashSale.getHotelId());
            orderParams.put("targetName", flashSale.getHotelName());
            orderParams.put("checkInDate", flashSale.getStartTime().toLocalDate().toString());
            orderParams.put("nights", 1);
            orderParams.put("totalAmount", flashSale.getSalePrice().toString());
            
            Result<Map<String, Object>> orderResult = orderFeignClient.createOrder(orderParams, null);
            
            if (orderResult.getCode() == 200 && orderResult.getData() != null) {
                // 订单创建成功后，同步更新数据库库存
                flashSaleMapper.decrementInventory(id);
                
                String orderNo = orderResult.getData().get("orderNo").toString();
                return "抢购成功，订单号：" + orderNo;
            }
            
            // 订单创建失败，回滚Redis库存
            redisUtils.increment(inventoryKey, 1);
            redisUtils.delete(orderKey);
            return "订单创建失败，请稍后重试";
            
        } finally {
            redisUtils.unLock(lockKey);
        }
    }

    @Override
    public int getRemainInventory(Long id) {
        String inventoryKey = SECKILL_INVENTORY_PREFIX + id;
        
        String cached = redisUtils.get(inventoryKey);
        if (cached != null) {
            return Integer.parseInt(cached);
        }
        
        FlashSale flashSale = flashSaleMapper.selectById(id);
        if (flashSale != null) {
            int remain = flashSale.getRemainingInventory();
            redisUtils.set(inventoryKey, String.valueOf(remain), 3600);
            return remain;
        }
        return 0;
    }
}