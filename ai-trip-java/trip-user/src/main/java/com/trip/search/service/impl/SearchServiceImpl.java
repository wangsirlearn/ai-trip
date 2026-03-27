package com.trip.search.service.impl;

import com.trip.search.service.SearchService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SearchServiceImpl implements SearchService {

    @Override
    public Map<String, Object> searchHotel(String keyword, int page, int size) {
        List<Map<String, Object>> list = new ArrayList<>();
        
        Map<String, Object> hotel1 = new HashMap<>();
        hotel1.put("id", 1);
        hotel1.put("name", "上海外滩酒店");
        hotel1.put("city", "上海");
        hotel1.put("rating", 4.8);
        hotel1.put("price", 888);
        list.add(hotel1);
        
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
        
        return data;
    }

    @Override
    public Map<String, Object> searchScenic(String keyword, int page, int size) {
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
        
        return data;
    }

    @Override
    public List<String> getSuggestions(String prefix) {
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
        return result;
    }

    @Override
    public List<Map<String, Object>> getHotWords() {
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
        
        return hotWords;
    }
}
