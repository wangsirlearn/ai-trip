package com.trip.search.controller;

import com.trip.common.result.Result;
import com.trip.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * =============================================================================
 * 搜索模块Controller - 提供全文搜索、搜索建议、热词排行等功能
 * =============================================================================
 * 
 * 功能说明：
 *   1. 搜索酒店 - 根据关键词搜索酒店
 *   2. 搜索景点 - 根据关键词搜索景点
 *   3. 搜索建议 - 输入时返回自动补全建议
 *   4. 热词排行 - 返回搜索热度最高的关键词
 * 
 * 接口列表：
 *   GET /api/search/hotel    - 搜索酒店
 *   GET /api/search/scenic   - 搜索景点
 *   GET /api/search/suggest  - 搜索建议
 *   GET /api/search/hot     - 热词排行
 * 
 * 技术说明：
 *   - 搜索功能基于Elasticsearch实现
 *   - IK分词器用于中文分词
 *   - 多字段匹配提高搜索准确率
 * 
 * 返回格式：
 *   {
 *     "code": 200,
 *     "message": "success",
 *     "data": {}
 *   }
 * =============================================================================
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    /**
     * 搜索酒店
     * 
     * 说明：根据关键词搜索酒店，支持分页
     * 使用MultiMatchQuery实现中文全文检索
     * 
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页数量，默认10
     * @return 酒店搜索结果
     * 
     * 请求示例：
     * GET /api/search/hotel?keyword=上海&page=1&size=10
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {
     *     "list": [
     *       {"id": 1, "name": "上海外滩酒店", "city": "上海", "rating": 4.8, "price": 888}
     *     ],
     *     "total": 2,
     *     "page": 1,
     *     "size": 10
     *   }
     * }
     */
    @GetMapping("/hotel")
    public Result<Map<String, Object>> searchHotel(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> data = searchService.searchHotel(keyword, page, size);
        return Result.success(data);
    }

    /**
     * 搜索景点
     * 
     * 说明：根据关键词搜索景点
     * 使用MultiMatchQuery实现中文全文检索
     * 
     * @param keyword 搜索关键词
     * @param page 页码，默认1
     * @param size 每页数量，默认10
     * @return 景点搜索结果
     * 
     * 请求示例：
     * GET /api/search/scenic?keyword=迪士尼&page=1&size=10
     */
    @GetMapping("/scenic")
    public Result<Map<String, Object>> searchScenic(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Map<String, Object> data = searchService.searchScenic(keyword, page, size);
        return Result.success(data);
    }

    /**
     * 搜索建议
     * 
     * 说明：输入时返回自动补全建议（搜索联想词）
     * 使用PrefixQuery实现前缀匹配
     * 
     * @param prefix 输入前缀
     * @return 建议关键词列表
     * 
     * 请求示例：
     * GET /api/search/suggest?prefix=上海
     * 
     * 返回示例：
     * {"code": 200, "message": "success", "data": ["上海外滩酒店", "上海迪士尼"]}
     */
    @GetMapping("/suggest")
    public Result<List<String>> getSuggest(@RequestParam String prefix) {
        
        List<String> suggestions = searchService.getSuggestions(prefix);
        return Result.success(suggestions);
    }

    /**
     * 热词排行
     * 
     * 说明：返回搜索热度最高的关键词排行
     * 按viewCount排序返回Top10
     * 
     * @return 热词列表
     * 
     * 请求示例：
     * GET /api/search/hot
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": [
     *     {"word": "上海", "count": 1000},
     *     {"word": "杭州", "count": 800},
     *     {"word": "迪士尼", "count": 600}
     *   ]
     * }
     */
    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHotWords() {
        
        List<Map<String, Object>> hotWords = searchService.getHotWords();
        return Result.success(hotWords);
    }
}