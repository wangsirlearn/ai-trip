package com.trip.merchant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.merchant.entity.Merchant;
import com.trip.merchant.mapper.MerchantMapper;
import com.trip.merchant.service.MerchantService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Override
    public String register(String name, String phone, String email) {
        Merchant merchant = new Merchant();
        merchant.setName(name);
        merchant.setPhone(phone);
        merchant.setEmail(email);
        merchant.setStatus(0);
        merchant.setTotalRevenue(BigDecimal.ZERO);
        merchant.setTotalOrders(0);
        merchant.setAvgRating(BigDecimal.valueOf(5.0));
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        this.save(merchant);
        return "入驻申请已提交，请等待审核";
    }

    @Override
    public Merchant getInfo(Long userId) {
        return this.lambdaQuery()
                .eq(Merchant::getUserId, userId)
                .one();
    }

    @Override
    public Map<String, Object> getStatistics(Long merchantId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", 56800);
        stats.put("totalOrders", 68);
        stats.put("totalSales", 156800);
        stats.put("avgRating", 4.8);
        stats.put("todayOrders", 5);
        stats.put("todayRevenue", 3200);
        return stats;
    }

    @Override
    public Map<String, Object> getOrders(Long merchantId, int page, int size) {
        Map<String, Object> data = new HashMap<>();
        data.put("list", new Object[]{});
        data.put("total", 0);
        return data;
    }

    @Override
    public String handleOrder(String orderNo, Integer action) {
        return action == 1 ? "订单已确认" : "订单已拒绝";
    }
}