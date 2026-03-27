package com.trip.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.merchant.entity.Merchant;
import java.util.Map;

public interface MerchantService extends IService<Merchant> {
    
    String register(String name, String phone, String email);
    
    Merchant getInfo(Long userId);
    
    Map<String, Object> getStatistics(Long merchantId);
    
    Map<String, Object> getOrders(Long merchantId, int page, int size);
    
    String handleOrder(String orderNo, Integer action);
}