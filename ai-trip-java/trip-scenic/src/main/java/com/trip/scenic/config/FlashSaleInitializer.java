package com.trip.scenic.config;

import com.trip.scenic.service.ScenicFlashSaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlashSaleInitializer implements CommandLineRunner {

    private final ScenicFlashSaleService flashSaleService;

    @Override
    public void run(String... args) throws Exception {
        log.info("初始化秒杀库存到Redis...");
        
        try {
            List<com.trip.scenic.entity.ScenicFlashSale> sales = flashSaleService.getActiveFlashSales();
            for (com.trip.scenic.entity.ScenicFlashSale sale : sales) {
                flashSaleService.syncInventoryToRedis(sale.getId());
                log.info("同步秒杀活动 {} 库存到Redis: {}", sale.getScenicName(), sale.getRemainingInventory());
            }
        } catch (Exception e) {
            log.warn("初始化Redis库存跳过: {}", e.getMessage());
        }
    }
}