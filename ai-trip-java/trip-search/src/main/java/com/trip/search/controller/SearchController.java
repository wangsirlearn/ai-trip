package com.trip.search.controller;

import com.trip.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/**
 * 搜索模块Controller
 * 提供全文搜索、搜索建议、热词排行等功能
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    /**
     * 搜索酒店
     * 使用Elasticsearch进行全文搜索
     */
    @GetMapping("/hotel")
    public Result<Map<String, Object>> searchHotel(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        // 简化实现：返回模拟数据
        // 实际需要连接Elasticsearch进行搜索
        List<Map<String, Object>> list = new ArrayList<>();
        
        Map<String, Object> hotel = new HashMap<>();
        hotel.put("id", 1);
        hotel.put("name", "上海外滩酒店");
        hotel.put("city", "上海");
        hotel.put("rating", 4.8);
        hotel.put("price", 888);
        list.add(hotel);
        
        Map<String, Object> hotel2 = new HashMap<>();
        hotel2.put("id", 2);
        hotel2.put("name", "上海静安香格里拉");
        hotel2.put("city", "上海");
        hotel2.put("rating", 4.9);
        hotel2.put("price", 1688);
        list.add(hotel2);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 搜索景点
     */
    @GetMapping("/scenic")
    public Result<Map<String, Object>> searchScenic(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Map<String, Object>> list = new ArrayList<>();
        
        Map<String, Object> scenic = new HashMap<>();
        scenic.put("id", 1);
        scenic.put("name", "上海迪士尼乐园");
        scenic.put("city", "上海");
        scenic.put("rating", 4.7);
        scenic.put("ticketPrice", 475);
        list.add(scenic);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        
        return Result.success(data);
    }

    /**
     * 搜索建议（自动补全）
     * 输入拼音或首字母时返回相关关键词
     */
    @GetMapping("/suggest")
    public Result<List<String>> getSuggest(@RequestParam String prefix) {
        // 模拟搜索建议
        List<String> suggestions = Arrays.asList(
            "上海外滩酒店",
            "上海迪士尼",
            "上海静安寺",
            "上海东方明珠"
        );
        
        // 简单过滤（实际应该用ES的completion suggester）
        List<String> result = new ArrayList<>();
        for (String s : suggestions) {
            if (s.contains(prefix)) {
                result.add(s);
            }
        }
        
        return Result.success(result);
    }

    /**
     * 热词排行
     * 返回搜索热度最高的关键词
     */
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHotWords() {
        List<Map<String, Object>> hotWords = new ArrayList<>();
        
        Map<String, Object> word1 = new HashMap<>();
        word1.put("word", "上海");
        word1.put("count", 1000);
        hotWords.add(word1);
        
        Map<String, Object> word2 = new HashMap<>();
        word2.put("word", "杭州");
        word2.put("count", 800);
        hotWords.add(word2);
        
        Map<String, Object> word3 = new HashMap<>();
        word3.put("word", "迪士尼");
        word3.put("count", 600);
        hotWords.add(word3);
        
        return Result.success(hotWords);
    }
}