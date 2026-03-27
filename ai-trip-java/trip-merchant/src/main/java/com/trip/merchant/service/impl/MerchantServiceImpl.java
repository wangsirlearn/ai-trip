package com.trip.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.common.exception.BusinessException;
import com.trip.common.result.Result;
import com.trip.merchant.entity.Merchant;
import com.trip.merchant.feign.OrderFeignClient;
import com.trip.merchant.mapper.MerchantMapper;
import com.trip.merchant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    private final OrderFeignClient orderFeignClient;

    /**
     * 商家入驻注册
     * 
     * @param userId 商家用户ID
     * @param name 商家名称
     * @param phone 联系电话
     * @param email 邮箱
     * @return 注册结果
     */
    @Override
    public String register(Long userId, String name, String phone, String email) {
        // 参数校验
        if (name == null || name.isEmpty()) {
            throw new BusinessException("商家名称不能为空");
        }
        if (phone == null || phone.isEmpty()) {
            throw new BusinessException("联系电话不能为空");
        }
        
        // 检查是否已入驻
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant existing = this.getOne(wrapper);
        if (existing != null) {
            throw new BusinessException("您已完成入驻，请勿重复申请");
        }
        
        // 创建商家信息
        Merchant merchant = new Merchant();
        merchant.setUserId(userId);
        merchant.setName(name);
        merchant.setPhone(phone);
        merchant.setEmail(email);
        merchant.setStatus(0);  // 待审核
        merchant.setTotalRevenue(BigDecimal.ZERO);
        merchant.setTotalOrders(0);
        merchant.setAvgRating(BigDecimal.valueOf(5.0));
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        
        this.save(merchant);
        return "入驻申请已提交，请等待审核";
    }

    /**
     * 根据userId获取商家ID
     */
    @Override
    public Long getMerchantIdByUserId(Long userId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = this.getOne(wrapper);
        return merchant != null ? merchant.getId() : null;
    }

    /**
     * 获取商家信息
     * 
     * @param merchantId 商家ID
     * @return 商家信息
     */
    @Override
    public Map<String, Object> getInfo(Long merchantId) {
        Merchant merchant = this.getById(merchantId);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("id", merchant.getId());
        info.put("name", merchant.getName());
        info.put("phone", merchant.getPhone());
        info.put("email", merchant.getEmail());
        info.put("address", merchant.getAddress());
        info.put("status", merchant.getStatus());
        info.put("statusText", getStatusText(merchant.getStatus()));
        info.put("totalRevenue", merchant.getTotalRevenue());
        info.put("totalOrders", merchant.getTotalOrders());
        info.put("avgRating", merchant.getAvgRating());
        info.put("createTime", merchant.getCreateTime());
        
        return info;
    }

    /**
     * 获取经营统计
     * 从订单服务统计该商家的订单数据
     * 
     * @param merchantId 商家ID
     * @param token 用户Token
     * @return 统计数据
     */
    @Override
    public Map<String, Object> getStatistics(Long merchantId, String token) {
        Merchant merchant = this.getById(merchantId);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        // 传入merchantId和token获取该商家的订单
        Result<Map<String, Object>> orderResult = orderFeignClient.getMerchantOrders(merchantId, null, 1, 100, token);
        
        BigDecimal totalRevenue;
        int totalOrders;
        int todayOrders = 0;
        BigDecimal todayRevenue = BigDecimal.ZERO;
        BigDecimal avgRating = merchant.getAvgRating();


        if (orderResult != null && orderResult.getCode() == 200 && orderResult.getData() != null) {
            // 实际应该按merchantId过滤，这里简化处理
            totalOrders = merchant.getTotalOrders();
            totalRevenue = merchant.getTotalRevenue();
            
            // 统计今日数据
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            // 实际应查询数据库获取今日订单
        } else {
            // 使用商家表的统计数据
            totalOrders = merchant.getTotalOrders() != null ? merchant.getTotalOrders() : 0;
            totalRevenue = merchant.getTotalRevenue() != null ? merchant.getTotalRevenue() : BigDecimal.ZERO;
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalOrders", totalOrders);
        stats.put("totalSales", totalRevenue.multiply(BigDecimal.valueOf(1.2)));  // 估算总销售额
        stats.put("avgRating", avgRating);
        stats.put("todayOrders", todayOrders);
        stats.put("todayRevenue", todayRevenue);
        
        // 月度趋势（模拟数据）
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = LocalDate.now().minusMonths(i);
            Map<String, Object> monthStat = new HashMap<>();
            monthStat.put("month", month.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            monthStat.put("orders", (int) (Math.random() * 50 + 10));
            monthStat.put("revenue", BigDecimal.valueOf(Math.random() * 10000 + 5000));
            monthlyData.add(monthStat);
        }
        stats.put("monthlyData", monthlyData);
        
        return stats;
    }

    /**
     * 获取商家订单列表
     * 
     * @param merchantId 商家ID
     * @param token 用户Token
     * @param page 页码
     * @param size 每页数量
     * @return 订单列表
     */
    @Override
    public Map<String, Object> getOrders(Long merchantId, String token, int page, int size) {
        // 根据商家ID和token获取订单
        Result<Map<String, Object>> result = orderFeignClient.getMerchantOrders(merchantId, null, page, size, token);
        
        if (result != null && result.getCode() == 200 && result.getData() != null) {
            return result.getData();
        }
        
        // 如果调用失败或返回空，返回空列表
        Map<String, Object> data = new HashMap<>();
        data.put("list", new ArrayList<>());
        data.put("total", 0);
        data.put("page", page);
        data.put("size", size);
        return data;
    }

    /**
     * 处理订单（确认/拒绝）
     * 
     * @param orderNo 订单号
     * @param action 操作：1确认 2拒绝
     * @param merchantId 商家ID（用于校验订单是否属于该商家）
     * @param token 用户Token
     * @return 处理结果
     */
    @Override
    public String handleOrder(String orderNo, Integer action, Long merchantId, String token) {
        if (orderNo == null || orderNo.isEmpty()) {
            throw new BusinessException("订单号不能为空");
        }
        if (action == null || (action != 1 && action != 2)) {
            throw new BusinessException("操作类型错误");
        }
        
        // 先校验订单是否属于该商家
        Result<Map<String, Object>> orderResult = orderFeignClient.getOrderDetail(orderNo, token);
        if (orderResult == null || orderResult.getCode() != 200 || orderResult.getData() == null) {
            throw new BusinessException("订单不存在");
        }
        
        Map<String, Object> orderData = orderResult.getData();
        Object orderMerchantIdObj = orderData.get("merchantId");
        Long orderMerchantId = orderMerchantIdObj != null ? Long.parseLong(orderMerchantIdObj.toString()) : null;
        
        // 校验订单商家ID匹配
        if (!merchantId.equals(orderMerchantId)) {
            throw new BusinessException("无权操作该订单");
        }
        
        if (action == 1) {
            // 确认订单 - 调用order服务确认
            Result<String> result = orderFeignClient.confirmOrder(orderNo, token);
            if (result != null && result.getCode() == 200) {
                return "订单已确认";
            }
            throw new BusinessException("确认失败: " + result.getMessage());
        } else {
            // 拒绝/取消订单 - 调用order服务取消
            Result<String> result = orderFeignClient.cancelOrder(orderNo, token);
            if (result != null && result.getCode() == 200) {
                return "订单已拒绝";
            }
            throw new BusinessException("拒绝失败: " + result.getMessage());
        }
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "正常营业";
            case 2: return "暂停营业";
            case 3: return "已禁用";
            default: return "未知";
        }
    }
}