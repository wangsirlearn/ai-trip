package com.trip.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.common.exception.BusinessException;
import com.trip.order.entity.Order;
import com.trip.order.mapper.OrderMapper;
import com.trip.order.service.OrderService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 订单Service实现类
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Override
    public Order createOrder(Long userId, Integer type, Long targetId, String targetName,
                             java.time.LocalDate checkInDate, Integer nights, java.math.BigDecimal totalAmount) {
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6));
        order.setUserId(userId);
        order.setType(type);
        order.setTargetId(targetId);
        order.setTargetName(targetName);
        order.setCheckInDate(checkInDate);
        order.setNights(nights);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);  // 待支付
        order.setCreateTime(LocalDateTime.now());
        
        this.save(order);
        return order;
    }

    @Override
    public List<Order> listUserOrders(Long userId, Integer status, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        return this.list(wrapper);
    }

    @Override
    public void payOrder(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = this.getOne(wrapper);
        
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态异常");
        }
        
        order.setStatus(1);  // 已支付
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void cancelOrder(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = this.getOne(wrapper);
        
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待支付的订单可以取消");
        }
        
        order.setStatus(3);  // 已取消
        this.updateById(order);
    }
}