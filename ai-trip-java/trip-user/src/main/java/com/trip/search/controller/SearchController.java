package com.trip.search.controller;

import com.trip.common.result.Result;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @GetMapping("/hotel")
    public Result<Map<String, Object>> searchHotel(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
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

    @GetMapping("/suggest")
    public Result<List<String>> getSuggest(@RequestParam String prefix) {
        List<String> suggestions = Arrays.asList(
            "上海外滩酒店",
            "上海迪士尼",
            "上海静安寺",
            "上海东方明珠"
        );
        
        List<String> result = new ArrayList<>();
        for (String s : suggestions) {
            if (s.contains(prefix)) {
                result.add(s);
            }
        }
        
        return Result.success(result);
    }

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
