package com.trip.scenic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.trip.common.exception.BusinessException;
import com.trip.scenic.entity.Scenic;
import com.trip.scenic.mapper.ScenicMapper;
import com.trip.scenic.service.ScenicService;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 景点Service实现类
 */
@Service
public class ScenicServiceImpl extends ServiceImpl<ScenicMapper, Scenic> implements ScenicService {

    @Override
    public List<Scenic> listScenics(String city, int page, int size) {
        LambdaQueryWrapper<Scenic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Scenic::getStatus, 1);
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Scenic::getCity, city);
        }
        wrapper.orderByDesc(Scenic::getRating);
        
        int offset = (page - 1) * size;
        wrapper.last("LIMIT " + offset + ", " + size);
        
        return this.list(wrapper);
    }

    @Override
    public Scenic getScenicDetail(Long id) {
        Scenic scenic = this.getById(id);
        if (scenic == null || scenic.getStatus() == 0) {
            throw new BusinessException("景点不存在或已下架");
        }
        return scenic;
    }
}