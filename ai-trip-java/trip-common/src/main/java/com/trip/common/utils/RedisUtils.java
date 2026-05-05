package com.trip.common.utils;

import lombok.RequiredArgsConstructor;
import org.redisson.RedissonRedLock;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * Redis工具类 - 提供高并发场景下的Redis操作
 */
@Component
@RequiredArgsConstructor
public class RedisUtils {

    private final RedissonClient redissonClient;

    // ==================== Redisson分布式锁 ====================

    /**
     * 获取分布式锁（Redisson）
     * 
     * 优势：
     *  - 自动看门狗机制（锁自动续期）
     *  - 可重入锁
     *  - 公平锁支持
     * 
     * @param lockKey 锁的key
     * @return RLock 对象
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 尝试获取锁（Redisson）
     * 
     * @param lockKey 锁的key
     * @param waitTime 等待时间（秒）
     * @param leaseTime 锁持有时间（秒）
     * @return true=获取成功 false=获取失败
     */
    public boolean tryLock(String lockKey, long waitTime, long leaseTime) {
        try {
            RLock lock = redissonClient.getLock(lockKey);
            return lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 尝试获取锁（Redisson）- 默认30秒持有时间
     */
    public boolean tryLock(String lockKey, long waitTime) {
        return tryLock(lockKey, waitTime, 30);
    }

    /**
     * 获取锁并执行业务（推荐使用）
     * 
     * @param lockKey 锁的key
     * @param waitTime 等待时间
     * @param leaseTime 持有时间
     * @param callback 业务回调
     * @return true=成功执行 false=获取锁失败
     */
    public boolean executeWithLock(String lockKey, long waitTime, long leaseTime, Runnable callback) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                callback.run();
                return true;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return false;
    }

    /**
     * 释放锁（Redisson）
     */
    public void unLock(String lockKey) {
        RLock lock = redissonClient.getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    // ==================== 哨兵模式/集群模式分布式锁 ====================

    /**
     * 红锁（Redisson）- 用于哨兵/集群模式
     * 
     * @param lockKeys 多个锁的key
     * @return RedissonRedLock
     */
    public RedissonRedLock getRedLock(String... lockKeys) {
        RLock[] locks = new RLock[lockKeys.length];
        for (int i = 0; i < lockKeys.length; i++) {
            locks[i] = redissonClient.getLock(lockKeys[i]);
        }
        return new RedissonRedLock(locks);
    }

    // ==================== Redis基础操作（通过Redisson） ====================

    /**
     * 设置缓存
     */
    public void set(String key, String value, long timeout) {
        redissonClient.getBucket(key).set(value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 获取缓存
     */
    public String get(String key) {
        return (String) redissonClient.getBucket(key).get();
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        redissonClient.getBucket(key).delete();
    }

    /**
     * 判断key是否存在
     */
    public boolean exists(String key) {
        return redissonClient.getBucket(key).isExists();
    }

    /**
     * 计数器 - 原子递增
     */
    public long increment(String key, long delta) {
        return redissonClient.getAtomicLong(key).addAndGet(delta);
    }

    // ==================== 酒店排名（通过Redisson） ====================

    private static final String HOTEL_RANKING_KEY = "hotel:ranking:";

    /**
     * 酒店点击/浏览 - 增加热度（权重1分）
     */
    public void hotelIncClick(Long hotelId) {
        redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "click:" + hotelId).addAndGet(1);
        // 同时记录酒店ID到集合，方便后续遍历
        redissonClient.getSet(HOTEL_RANKING_KEY + "ids").add(hotelId);
    }

    /**
     * 酒店收藏 - 增加热度（权重5分）
     */
    public void hotelIncFavorite(Long hotelId) {
        redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "favorite:" + hotelId).addAndGet(5);
        redissonClient.getSet(HOTEL_RANKING_KEY + "ids").add(hotelId);
    }

    /**
     * 酒店订单 - 增加热度（权重10分）
     */
    public void hotelIncOrder(Long hotelId) {
        redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "order:" + hotelId).addAndGet(10);
        redissonClient.getSet(HOTEL_RANKING_KEY + "ids").add(hotelId);
    }



    /**
     * 获取酒店排名详情（含分数）
     */
    public List<Map<String, Object>> getHotelRankingDetail(int limit) {
        Map<Long, Double> scores = calculateHotelScores();
        List<Long> topIds = scores.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Long hotelId : topIds) {
            Map<String, Object> item = new HashMap<>();
            item.put("hotelId", hotelId);
            
            long click = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "click:" + hotelId).get();
            long favorite = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "favorite:" + hotelId).get();
            long order = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "order:" + hotelId).get();
            
            double score = click * 1 + favorite * 5 + order * 10;
            
            item.put("clickCount", click);
            item.put("favoriteCount", favorite);
            item.put("orderCount", order);
            item.put("score", score);
            result.add(item);
        }
        
        return result;
    }

    /**
     * 计算所有酒店的综合得分
     */
    private Map<Long, Double> calculateHotelScores() {
        Map<Long, Double> scores = new HashMap<>();
        
        // 获取所有有热度的酒店ID
        Set<Object> hotelIds = redissonClient.getSet(HOTEL_RANKING_KEY + "ids").readAll();
        
        for (Object obj : hotelIds) {
            Long hotelId = Long.parseLong(obj.toString());
            
            long click = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "click:" + hotelId).get();
            long favorite = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "favorite:" + hotelId).get();
            long order = redissonClient.getAtomicLong(HOTEL_RANKING_KEY + "order:" + hotelId).get();
            
            double score = click * 1 + favorite * 5 + order * 10;
            scores.put(hotelId, score);
        }
        
        return scores;
    }
}