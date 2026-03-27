package com.trip.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.order.entity.Order;
import java.util.List;

public interface OrderService extends IService<Order> {
    
    Order createOrder(Long userId, Integer type, Long targetId, String targetName, 
                      java.time.LocalDate checkInDate, Integer nights, java.math.BigDecimal totalAmount);
    
    List<Order> listUserOrders(Long userId, Integer status, int page, int size);
    
    void payOrder(String orderNo);
    
    void cancelOrder(String orderNo);
}
