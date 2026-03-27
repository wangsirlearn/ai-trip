package com.trip.search.service;

import java.util.List;
import java.util.Map;

public interface SearchService {
    
    Map<String, Object> searchHotel(String keyword, int page, int size);
    
    Map<String, Object> searchScenic(String keyword, int page, int size);
    
    List<String> getSuggestions(String prefix);
    
    List<Map<String, Object>> getHotWords();
}
