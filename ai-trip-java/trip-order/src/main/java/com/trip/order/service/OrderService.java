package com.trip.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.order.entity.Order;
import java.util.List;

/**
 * 订单Service接口
 */
public interface OrderService extends IService<Order> {
    
    /**
     * 创建订单
     */
    Order createOrder(Long userId, Integer type, Long targetId, String targetName, 
                      java.time.LocalDate checkInDate, Integer nights, java.math.BigDecimal totalAmount);
    
    /**
     * 获取用户订单列表
     */
    List<Order> listUserOrders(Long userId, Integer status, int page, int size);
    
    /**
     * 支付订单
     */
    void payOrder(String orderNo);
    
    /**
     * 取消订单
     */
    void cancelOrder(String orderNo);
}