package com.trip.scenic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.trip.scenic.entity.Scenic;
import java.util.List;

/**
 * 景点Service接口
 */
public interface ScenicService extends IService<Scenic> {
    
    /**
     * 分页查询景点列表
     */
    List<Scenic> listScenics(String city, int page, int size);
    
    /**
     * 获取景点详情
     */
    Scenic getScenicDetail(Long id);
}