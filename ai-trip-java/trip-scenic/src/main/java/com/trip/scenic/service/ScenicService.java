package com.trip.scenic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.scenic.entity.Scenic;
import java.util.List;

/**
 * 景点Service接口
 */
public interface ScenicService extends IService<Scenic> {
    
    List<Scenic> listScenics(String city, int page, int size);
    
    Scenic getScenicDetail(Long id);
    
    java.util.Map<String, Object> bookTicket(Long scenicId);
    
    String verifyTicket(String code);
}