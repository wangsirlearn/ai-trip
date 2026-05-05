package com.trip.scenic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.exception.BusinessException;
import com.trip.common.result.Result;
import com.trip.common.utils.RedisUtils;
import com.trip.scenic.entity.FlashSaleOrder;
import com.trip.scenic.entity.Scenic;
import com.trip.scenic.entity.ScenicFlashSale;
import com.trip.scenic.feign.OrderFeignClient;
import com.trip.scenic.mapper.FlashSaleOrderMapper;
import com.trip.scenic.mapper.ScenicFlashSaleMapper;
import com.trip.scenic.mapper.ScenicMapper;
import com.trip.scenic.service.ScenicFlashSaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScenicFlashSaleServiceImpl implements ScenicFlashSaleService {

    private static final String FLASH_SALE_STOCK_KEY = "flash_sale:stock:";
    private static final String FLASH_SALE_USER_KEY = "flash_sale:user:";
    private static final String FLASH_SALE_QUEUE_KEY = "flash_sale:queue:";
    private static final String FLASH_SALE_LOCK_KEY = "flash_sale:lock:";
    private static final String FLASH_SALE_VIP_STOCK_KEY = "flash_sale:vip:stock:";

    private final ScenicFlashSaleMapper flashSaleMapper;
    private final FlashSaleOrderMapper flashSaleOrderMapper;
    private final ScenicMapper scenicMapper;
    private final RedisUtils redisUtils;
    private final StringRedisTemplate redisTemplate;
    private final OrderFeignClient orderFeignClient;

    @Override
    public List<ScenicFlashSale> getActiveFlashSales() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<ScenicFlashSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(ScenicFlashSale::getStartTime, now)
              .ge(ScenicFlashSale::getEndTime, now)
              .orderByAsc(ScenicFlashSale::getStartTime);
        return flashSaleMapper.selectList(wrapper);
    }

    @Override
    public ScenicFlashSale getFlashSaleDetail(Long id) {
        return flashSaleMapper.selectById(id);
    }

    @Override
    public Map<String, Object> getFlashSaleDetailByScenicId(Long scenicId) {
        LambdaQueryWrapper<ScenicFlashSale> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScenicFlashSale::getScenicId, scenicId)
               .le(ScenicFlashSale::getStartTime, LocalDateTime.now())
               .ge(ScenicFlashSale::getEndTime, LocalDateTime.now());
        ScenicFlashSale flashSale = flashSaleMapper.selectOne(wrapper);
        
        if (flashSale == null) {
            return null;
        }
        
        return buildFlashSaleDetail(flashSale);
    }

    @Override
    @Transactional
    public Map<String, Object> seckill(Long flashSaleId, Long userId, Integer userVipLevel, Integer quantity, String token) {
        LocalDateTime now = LocalDateTime.now();
        
        ScenicFlashSale flashSale = flashSaleMapper.selectById(flashSaleId);
        if (flashSale == null) {
            throw new BusinessException("秒杀活动不存在");
        }
        
        if (now.isBefore(flashSale.getStartTime())) {
            throw new BusinessException("秒杀活动尚未开始");
        }
        
        if (now.isAfter(flashSale.getEndTime())) {
            throw new BusinessException("秒杀活动已结束");
        }
        
        if (flashSale.getStatus() == 2) {
            throw new BusinessException("秒杀活动已结束");
        }
        
        int vipLevel = userVipLevel != null ? userVipLevel : 0;
        int vipMinLevel = flashSale.getVipMinLevel() != null ? flashSale.getVipMinLevel() : 0;
        
        if (flashSale.getVipOnly() != null && flashSale.getVipOnly() == 1) {
            if (vipLevel < vipMinLevel) {
                throw new BusinessException("该活动仅限VIP" + vipMinLevel + "级以上用户参与");
            }
        }

        int limitPerUser;
        if (vipLevel >= vipMinLevel && vipLevel > 0) {
            limitPerUser = flashSale.getVipLimitPerUser() != null ? flashSale.getVipLimitPerUser() : 3;
        } else {
            limitPerUser = flashSale.getLimitPerUser() != null ? flashSale.getLimitPerUser() : 1;
        }
        
        if (quantity == null || quantity <= 0 || quantity > limitPerUser) {
            throw new BusinessException("购买数量超出限制，最多" + limitPerUser + "张");
        }

        String userLimitKey = FLASH_SALE_USER_KEY + flashSaleId + ":" + userId;
        String userBoughtStr = redisTemplate.opsForValue().get(userLimitKey);
        int userBought = userBoughtStr != null ? Integer.parseInt(userBoughtStr) : 0;
        if (userBought + quantity > limitPerUser) {
            throw new BusinessException("您已购买过该商品，限购" + limitPerUser + "张");
        }

        String lockKey = FLASH_SALE_LOCK_KEY + flashSaleId;
        boolean locked = redisUtils.tryLock(lockKey, 10);
        if (!locked) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            String stockKey;
            Long remainingStock;
            
            if (vipLevel >= vipMinLevel && vipLevel > 0 && (flashSale.getVipInventory() == null || flashSale.getVipInventory() > 0)) {
                stockKey = FLASH_SALE_VIP_STOCK_KEY + flashSaleId;
            } else {
                stockKey = FLASH_SALE_STOCK_KEY + flashSaleId;
            }
            
            remainingStock = redisTemplate.opsForValue().decrement(stockKey, quantity);
            
            if (remainingStock == null || remainingStock < 0) {
                redisTemplate.opsForValue().increment(stockKey, quantity);
                throw new BusinessException("库存不足");
            }

            LambdaQueryWrapper<FlashSaleOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(FlashSaleOrder::getFlashSaleId, flashSaleId)
                      .eq(FlashSaleOrder::getUserId, userId);
            FlashSaleOrder existOrder = flashSaleOrderMapper.selectOne(orderWrapper);
            
            if (existOrder != null && existOrder.getStatus() != 2) {
                redisTemplate.opsForValue().increment(stockKey, quantity);
                throw new BusinessException("您已购买过该商品");
            }

            // 生成订单号
            String orderNo = "FS" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);
            
            FlashSaleOrder order = new FlashSaleOrder();
            order.setFlashSaleId(flashSaleId);
            order.setUserId(userId);
            order.setUserVipLevel(vipLevel);
            order.setScenicId(flashSale.getScenicId());
            order.setScenicName(flashSale.getScenicName());
            order.setQuantity(quantity);
            order.setPrice(flashSale.getSalePrice().multiply(java.math.BigDecimal.valueOf(quantity)));
            order.setOrderNo(orderNo);
            order.setStatus(0);
            order.setCreateTime(now);
            order.setUpdateTime(now);
            flashSaleOrderMapper.insert(order);

            redisTemplate.opsForValue().set(userLimitKey, String.valueOf(userBought + quantity), 24, TimeUnit.HOURS);

            // 调用订单服务创建正式订单（传入token验证用户身份）
            if (token != null && !token.isEmpty()) {
                try {
                    Map<String, Object> orderParams = new HashMap<>();
                    orderParams.put("type", 2);  // 2=景点秒杀
                    orderParams.put("targetId", flashSaleId);
                    orderParams.put("targetName", flashSale.getScenicName() + "-秒杀票");
                    orderParams.put("quantity", quantity);
                    orderParams.put("totalAmount", flashSale.getSalePrice().multiply(java.math.BigDecimal.valueOf(quantity)));
                    orderParams.put("orderNo", orderNo);
                    
                    Result<Map<String, Object>> orderResult = orderFeignClient.createOrder(orderParams, token);
                    if (orderResult == null || orderResult.getCode() != 200) {
                        log.warn("创建订单失败: {}", orderResult != null ? orderResult.getMessage() : "未知错误");
                    } else {
                        log.info("成功创建景点秒杀订单: {}, 用户: {}, 类型: 景点", orderNo, userId);
                    }
                } catch (Exception e) {
                    log.warn("调用订单服务失败: {}", e.getMessage());
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("orderNo", orderNo);
            result.put("scenicName", flashSale.getScenicName());
            result.put("quantity", quantity);
            result.put("price", order.getPrice());
            result.put("originalPrice", flashSale.getOriginalPrice().multiply(java.math.BigDecimal.valueOf(quantity)));
            result.put("discount", flashSale.getOriginalPrice().subtract(flashSale.getSalePrice()).multiply(java.math.BigDecimal.valueOf(quantity)));
            result.put("remainingStock", remainingStock);
            result.put("expireMinutes", 15);
            result.put("userVipLevel", vipLevel);
            result.put("vipLevelName", getVipLevelName(vipLevel));
            
            return result;
            
        } finally {
            redisUtils.unLock(lockKey);
        }
    }

    @Override
    @Transactional
    public void payFlashSaleOrder(String orderNo) {
        FlashSaleOrder order = getOrderByNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常");
        }
        
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        flashSaleOrderMapper.updateById(order);
        
        ScenicFlashSale flashSale = flashSaleMapper.selectById(order.getFlashSaleId());
        if (flashSale != null) {
            flashSale.setRemainingInventory(flashSale.getRemainingInventory() - order.getQuantity());
            flashSaleMapper.updateById(flashSale);
        }
    }

    @Override
    @Transactional
    public void cancelFlashSaleOrder(String orderNo) {
        FlashSaleOrder order = getOrderByNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待支付的订单可以取消");
        }
        
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        flashSaleOrderMapper.updateById(order);
        
        ScenicFlashSale flashSale = flashSaleMapper.selectById(order.getFlashSaleId());
        if (flashSale != null) {
            int userVipLevel = order.getUserVipLevel() != null ? order.getUserVipLevel() : 0;
            int vipMinLevel = flashSale.getVipMinLevel() != null ? flashSale.getVipMinLevel() : 0;
            
            if (userVipLevel >= vipMinLevel && userVipLevel > 0) {
                String vipStockKey = FLASH_SALE_VIP_STOCK_KEY + order.getFlashSaleId();
                redisTemplate.opsForValue().increment(vipStockKey, order.getQuantity());
            } else {
                String stockKey = FLASH_SALE_STOCK_KEY + order.getFlashSaleId();
                redisTemplate.opsForValue().increment(stockKey, order.getQuantity());
            }
        }
        
        String userLimitKey = FLASH_SALE_USER_KEY + order.getFlashSaleId() + ":" + order.getUserId();
        String userBoughtStr = redisTemplate.opsForValue().get(userLimitKey);
        if (userBoughtStr != null) {
            int userBought = Integer.parseInt(userBoughtStr) - order.getQuantity();
            if (userBought > 0) {
                redisTemplate.opsForValue().set(userLimitKey, String.valueOf(userBought), 24, TimeUnit.HOURS);
            } else {
                redisTemplate.delete(userLimitKey);
            }
        }
    }

    @Override
    public Map<String, Object> getUserFlashSaleOrders(Long userId) {
        LambdaQueryWrapper<FlashSaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlashSaleOrder::getUserId, userId)
               .orderByDesc(FlashSaleOrder::getCreateTime);
        List<FlashSaleOrder> orders = flashSaleOrderMapper.selectList(wrapper);
        
        List<Map<String, Object>> list = new ArrayList<>();
        for (FlashSaleOrder order : orders) {
            Map<String, Object> item = new HashMap<>();
            item.put("orderNo", order.getOrderNo());
            item.put("scenicName", order.getScenicName());
            item.put("quantity", order.getQuantity());
            item.put("price", order.getPrice());
            item.put("status", order.getStatus());
            item.put("createTime", order.getCreateTime());
            item.put("payTime", order.getPayTime());
            list.add(item);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        return result;
    }

    @Override
    public void syncInventoryToRedis(Long flashSaleId) {
        ScenicFlashSale flashSale = flashSaleMapper.selectById(flashSaleId);
        if (flashSale != null) {
            String stockKey = FLASH_SALE_STOCK_KEY + flashSaleId;
            redisTemplate.opsForValue().set(stockKey, String.valueOf(flashSale.getRemainingInventory()), 24, TimeUnit.HOURS);
            
            if (flashSale.getVipInventory() != null && flashSale.getVipInventory() > 0) {
                String vipStockKey = FLASH_SALE_VIP_STOCK_KEY + flashSaleId;
                redisTemplate.opsForValue().set(vipStockKey, String.valueOf(flashSale.getVipRemainingInventory()), 24, TimeUnit.HOURS);
            }
        }
    }

    private FlashSaleOrder getOrderByNo(String orderNo) {
        LambdaQueryWrapper<FlashSaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlashSaleOrder::getOrderNo, orderNo);
        return flashSaleOrderMapper.selectOne(wrapper);
    }

    private Map<String, Object> buildFlashSaleDetail(ScenicFlashSale flashSale) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", flashSale.getId());
        detail.put("scenicId", flashSale.getScenicId());
        detail.put("scenicName", flashSale.getScenicName());
        detail.put("originalPrice", flashSale.getOriginalPrice());
        detail.put("salePrice", flashSale.getSalePrice());
        
        detail.put("vipOnly", flashSale.getVipOnly());
        detail.put("vipMinLevel", flashSale.getVipMinLevel());
        detail.put("vipMinLevelName", getVipLevelName(flashSale.getVipMinLevel()));
        detail.put("vipInventory", flashSale.getVipInventory());
        detail.put("vipLimitPerUser", flashSale.getVipLimitPerUser());
        
        double discount = flashSale.getOriginalPrice().subtract(flashSale.getSalePrice())
                           .divide(flashSale.getOriginalPrice(), 2, java.math.RoundingMode.HALF_UP)
                           .doubleValue() * 100;
        detail.put("discount", String.format("%.0f", discount) + "%");
        
        String stockKey = FLASH_SALE_STOCK_KEY + flashSale.getId();
        String vipStockKey = FLASH_SALE_VIP_STOCK_KEY + flashSale.getId();
        String stockStr = redisTemplate.opsForValue().get(stockKey);
        String vipStockStr = redisTemplate.opsForValue().get(vipStockKey);
        int remainingStock = stockStr != null ? Integer.parseInt(stockStr) : flashSale.getRemainingInventory();
        int vipRemainingStock = vipStockStr != null ? Integer.parseInt(vipStockStr) : flashSale.getVipRemainingInventory();
        detail.put("remainingInventory", remainingStock);
        detail.put("totalInventory", flashSale.getTotalInventory());
        detail.put("vipRemainingInventory", vipRemainingStock);
        
        detail.put("limitPerUser", flashSale.getLimitPerUser());
        detail.put("startTime", flashSale.getStartTime());
        detail.put("endTime", flashSale.getEndTime());
        detail.put("status", flashSale.getStatus());
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(flashSale.getStartTime())) {
            detail.put("activityStatus", "即将开始");
        } else if (now.isAfter(flashSale.getEndTime())) {
            detail.put("activityStatus", "已结束");
        } else {
            detail.put("activityStatus", "抢购中");
        }
        
        return detail;
    }
    
    private String getVipLevelName(int level) {
        return switch (level) {
            case 0 -> "普通用户";
            case 1 -> "铜牌VIP";
            case 2 -> "银牌VIP";
            case 3 -> "金牌VIP";
            case 4 -> "钻石VIP";
            default -> "普通用户";
        };
    }
}