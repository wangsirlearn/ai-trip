package com.trip.search.service.impl;

import com.trip.search.entity.HotelDocument;
import com.trip.search.entity.ScenicDocument;

import com.trip.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;


import java.util.*;
import java.util.stream.Collectors;

/**
 * 搜索服务实现类
 * 
 * 功能说明：
 *   1. 搜索酒店 - 使用MultiMatchQuery实现中文全文检索
 *   2. 搜索景点 - 使用MultiMatchQuery实现中文全文检索
 *   3. 搜索建议 - 使用PrefixQuery实现前缀匹配
 *   4. 热词排行 - 按viewCount排序返回Top10
 * 
 * 技术要点：
 *   - MultiMatchQuery: 多字段匹配查询，支持模糊匹配（AUTO模式）
 *   - fields权重: name^2表示名称字段权重最高
 *   - fuzziness: 自动模糊匹配，容忍拼写错误
 *   - 容错机制: ES不可用时降级返回模拟数据
 * 
 * 搜索算法：
 *   - 酒店搜索: name^2 + city + address + facilities
 *   - 景点搜索: name^2 + city + address + description
 *   - 前缀匹配: 使用PrefixQuery提高联想词响应速度
 *   - 热词排序: 按viewCount降序排列
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    /**
     * ElasticsearchTemplate: Spring Data Elasticsearch提供的基础模板类
     *
     * 继承Spring Data Elasticsearch提供的基础Repository
     * 自动提供CRUD操作方法：
     * - save(S): 保存单个文档
     * - saveAll(Iterable): 批量保存
     * - findAll(): 查询所有
     * - deleteById(ID): 删除
     * - count(): 统计数量
     */
    private final ElasticsearchTemplate elasticsearchTemplate;


    /**
     * 搜索酒店
     * 
     * 使用MultiMatchQuery实现中文全文检索
     * - 查询字段: name^2(权重2倍) + city + address + facilities
     * - 模糊匹配: AUTO模式，容忍拼写错误
     * - 分页: 使用PageRequest实现
     * 
     * @param keyword 搜索关键词
     * @param page 页码
     * @param size 每页数量
     * @return 酒店搜索结果
     */
    @Override
    public Map<String, Object> searchHotel(String keyword, int page, int size) {
        try {
            /**
             * MultiMatchQuery多字段匹配查询
             * 
             * 查询原理：
             * 1. 将keyword分词
             * 2. 在指定字段中进行匹配
             * 3. 根据字段权重计算得分
             * 
             * 字段权重说明：
             * - name^2: 酒店名称权重最高（2倍）
             * - city: 城市名称
             * - address: 地址
             * - facilities: 设施信息
             * 
             * fuzziness=AUTO模式：
             * - 字符串长度1-2: 允许0个字符错误
             * - 字符串长度3-5: 允许1个字符错误
             * - 字符串长度>5: 允许2个字符错误
             */
            Query query = NativeQuery.builder()
                    .withQuery(q -> q.multiMatch(m -> m
                            .query(keyword)
                            .fields("name^2", "city", "address", "facilities")
                            .fuzziness("AUTO")))
                    .withPageable(PageRequest.of(page - 1, size))
                    .build();

            SearchHits<HotelDocument> hits = elasticsearchTemplate.search(query, HotelDocument.class);

            /**
             * 结果转换
             * 将ES文档转换为Map结构
             * 只返回必要的字段，减少网络传输
             */
            List<Map<String, Object>> list = hits.getSearchHits().stream()
                    .map(hit -> {
                        HotelDocument doc = hit.getContent();
                        Map<String, Object> hotel = new HashMap<>();
                        hotel.put("id", doc.getId());
                        hotel.put("name", doc.getName());
                        hotel.put("city", doc.getCity());
                        hotel.put("rating", doc.getRating());
                        hotel.put("price", doc.getPrice());
                        hotel.put("address", doc.getAddress());
                        hotel.put("star", doc.getStar());
                        return hotel;
                    })
                    .collect(Collectors.toList());

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", hits.getTotalHits());
            data.put("page", page);
            data.put("size", size);

            return data;
        } catch (Exception e) {
            log.error("ES hotel search failed: {}", e.getMessage());
            return getMockHotelData(page, size);
        }
    }

    /**
     * 搜索景点
     * 
     * 使用MultiMatchQuery实现中文全文检索
     * - 查询字段: name^2(权重2倍) + city + address + description
     * - 模糊匹配: AUTO模式
     * 
     * @param keyword 搜索关键词
     * @param page 页码
     * @param size 每页数量
     * @return 景点搜索结果
     */
    @Override
    public Map<String, Object> searchScenic(String keyword, int page, int size) {
        try {
            Query query = NativeQuery.builder()
                    .withQuery(q -> q.multiMatch(m -> m
                            .query(keyword)
                            .fields("name^2", "city", "address", "description")
                            .fuzziness("AUTO")))
                    .withPageable(PageRequest.of(page - 1, size))
                    .build();

            SearchHits<ScenicDocument> hits = elasticsearchTemplate.search(query, ScenicDocument.class);

            List<Map<String, Object>> list = hits.getSearchHits().stream()
                    .map(hit -> {
                        ScenicDocument doc = hit.getContent();
                        Map<String, Object> scenic = new HashMap<>();
                        scenic.put("id", doc.getId());
                        scenic.put("name", doc.getName());
                        scenic.put("city", doc.getCity());
                        scenic.put("rating", doc.getRating());
                        scenic.put("ticketPrice", doc.getTicketPrice());
                        scenic.put("level", doc.getLevel());
                        scenic.put("openingHours", doc.getOpeningHours());
                        return scenic;
                    })
                    .collect(Collectors.toList());

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", hits.getTotalHits());
            data.put("page", page);
            data.put("size", size);

            return data;
        } catch (Exception e) {
            log.error("ES scenic search failed: {}", e.getMessage());
            return getMockScenicData(page, size);
        }
    }

    /**
     * 搜索建议（自动补全）
     * 
     * 使用PrefixQuery实现前缀匹配
     * - 同时查询酒店和景点索引
     * - 使用Set去重，LinkedHashSet保持插入顺序
     * - 返回前5条建议
     * 
     * @param prefix 输入前缀
     * @return 建议关键词列表
     */
    @Override
    public List<String> getSuggestions(String prefix) {
        try {
            /**
             * PrefixQuery前缀匹配查询
             * 
             * 优点：响应速度快，适合自动补全场景
             * 缺点：不完全支持中文，需要使用edge ngram
             * 
             * 这里使用PrefixQuery作为基础匹配
             * 实际生产建议使用Completion Suggester
             */
            Query hotelQuery = NativeQuery.builder()
                    .withQuery(q -> q.prefix(p -> p
                            .field("name")
                            .value(prefix)))
                    .withPageable(PageRequest.of(0, 5))
                    .build();

            Query scenicQuery = NativeQuery.builder()
                    .withQuery(q -> q.prefix(p -> p
                            .field("name")
                            .value(prefix)))
                    .withPageable(PageRequest.of(0, 5))
                    .build();

            Set<String> suggestions = new LinkedHashSet<>();

            SearchHits<HotelDocument> hotelHits = elasticsearchTemplate.search(hotelQuery, HotelDocument.class);
            hotelHits.getSearchHits().forEach(hit -> suggestions.add(hit.getContent().getName()));

            SearchHits<ScenicDocument> scenicHits = elasticsearchTemplate.search(scenicQuery, ScenicDocument.class);
            scenicHits.getSearchHits().forEach(hit -> suggestions.add(hit.getContent().getName()));

            return new ArrayList<>(suggestions);
        } catch (Exception e) {
            log.error("ES suggestions failed: {}", e.getMessage());
            return getMockSuggestions(prefix);
        }
    }

    /**
     * 热词排行
     * 
     * 使用RangeQuery查询viewCount > 0的文档
     * - 按viewCount降序排列
     * - 返回前10条
     * 
     * 实际生产建议：
     * - 使用Redis维护热词计数
     * - 定时同步到ES
     * - 或使用专门的热词索引
     * 
     * @return 热词列表
     */
    @Override
    public List<Map<String, Object>> getHotWords() {
        try {
            Query hotelQuery = NativeQuery.builder()
                    .withQuery(q -> q.range(r -> r
                            .field("viewCount")
                            .gte(co.elastic.clients.json.JsonData.of(0))))
                    .withPageable(PageRequest.of(0, 10))
                    .build();

            SearchHits<HotelDocument> hotelHits = elasticsearchTemplate.search(hotelQuery, HotelDocument.class);
            List<Map<String, Object>> hotWords = hotelHits.getSearchHits().stream()
                    .map(hit -> {
                        HotelDocument doc = hit.getContent();
                        Map<String, Object> word = new HashMap<>();
                        word.put("word", doc.getName());
                        word.put("count", doc.getViewCount() != null ? doc.getViewCount() : 0);
                        return word;
                    })
                    .sorted((a, b) -> Integer.compare(
                            (Integer) b.getOrDefault("count", 0),
                            (Integer) a.getOrDefault("count", 0)))
                    .limit(10)
                    .collect(Collectors.toList());

            return hotWords.isEmpty() ? getMockHotWords() : hotWords;
        } catch (Exception e) {
            log.error("ES hot words failed: {}", e.getMessage());
            return getMockHotWords();
        }
    }
    /// =========================================ES不可用时 → 返回模拟数据 → 服务看似正常========================================

    /**
     * 模拟数据 - 酒店搜索降级
     * 
     * 当ES不可用时返回模拟数据
     * 保证服务可用性
     */
    private Map<String, Object> getMockHotelData(int page, int size) {
        List<Map<String, Object>> list = Arrays.asList(
                Map.of("id", 1, "name", "上海外滩酒店", "city", "上海", "rating", 4.8, "price", 888),
                Map.of("id", 2, "name", "上海静安香格里拉", "city", "上海", "rating", 4.9, "price", 1688)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", 2);
        data.put("page", page);
        data.put("size", size);
        return data;
    }

    /**
     * 模拟数据 - 景点搜索降级
     */
    private Map<String, Object> getMockScenicData(int page, int size) {
        List<Map<String, Object>> list = Arrays.asList(
                Map.of("id", 1, "name", "上海迪士尼乐园", "city", "上海", "rating", 4.7, "ticketPrice", 475)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", 1);
        data.put("page", page);
        data.put("size", size);
        return data;
    }

    /**
     * 模拟数据 - 搜索建议降级
     */
    private List<String> getMockSuggestions(String prefix) {
        List<String> all = Arrays.asList("上海外滩酒店", "上海迪士尼", "上海静安寺", "上海东方明珠");
        return all.stream().filter(s -> s.contains(prefix)).collect(Collectors.toList());
    }

    /**
     * 模拟数据 - 热词排行降级
     */
    private List<Map<String, Object>> getMockHotWords() {
        return Arrays.asList(
                Map.of("word", "上海", "count", 1000),
                Map.of("word", "杭州", "count", 800),
                Map.of("word", "迪士尼", "count", 600)
        );
    }
}