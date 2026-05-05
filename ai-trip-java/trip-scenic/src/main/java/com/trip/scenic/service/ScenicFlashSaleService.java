package com.trip.scenic.service;

import com.trip.scenic.entity.ScenicFlashSale;
import java.util.List;
import java.util.Map;

public interface ScenicFlashSaleService {
    
    List<ScenicFlashSale> getActiveFlashSales();
    
    ScenicFlashSale getFlashSaleDetail(Long id);
    
    Map<String, Object> getFlashSaleDetailByScenicId(Long scenicId);
    
    Map<String, Object> seckill(Long flashSaleId, Long userId, Integer userVipLevel, Integer quantity, String token);
    
    void payFlashSaleOrder(String orderNo);
    
    void cancelFlashSaleOrder(String orderNo);
    
    Map<String, Object> getUserFlashSaleOrders(Long userId);
    
    void syncInventoryToRedis(Long flashSaleId);
}