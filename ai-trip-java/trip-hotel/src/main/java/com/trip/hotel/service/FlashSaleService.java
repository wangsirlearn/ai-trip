package com.trip.hotel.service;

import com.trip.hotel.entity.FlashSale;
import java.util.List;

public interface FlashSaleService {
    
    List<FlashSale> getActiveList();
    
    FlashSale getDetail(Long id);
    
    String seckill(Long id, Long userId);
    
    int getRemainInventory(Long id);
}