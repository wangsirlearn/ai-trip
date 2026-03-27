package com.trip.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.merchant.entity.Merchant;
import java.util.Map;

public interface MerchantService extends IService<Merchant> {
    
    /**
     * 商家入驻注册
     */
    String register(Long userId, String name, String phone, String email);
    
    /**
     * 根据userId获取商家ID
     */
    Long getMerchantIdByUserId(Long userId);
    
    /**
     * 获取商家信息
     */
    Map<String, Object> getInfo(Long merchantId);
    
    /**
     * 获取经营统计
     */
    Map<String, Object> getStatistics(Long merchantId, String token);
    
    /**
     * 获取商家订单列表
     */
    Map<String, Object> getOrders(Long merchantId, String token, int page, int size);
    
    /**
     * 处理订单
     */
    String handleOrder(String orderNo, Integer action, Long merchantId, String token);
}