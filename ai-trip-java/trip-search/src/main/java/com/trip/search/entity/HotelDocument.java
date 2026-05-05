package com.trip.search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 酒店ES文档实体
 * 
 * ES索引结构说明：
 * - name: 酒店名称，使用ik_max_word分词，支持中文全文检索
 * - city: 城市，keyword类型用于精确查询和聚合
 * - district: 区域，keyword类型
 * - address: 地址，ik_max_word分词
 * - star: 星级（5星、4星等），keyword类型
 * - rating: 评分，double类型
 * - price: 价格，double类型
 * - facilities: 设施信息，ik_max_word分词（早餐/停车/WiFi等）
 * - images: 图片列表，文本类型
 * - viewCount: 浏览次数，用于热词排行排序
 * - createTime: 创建时间，date类型
 */
@Data
@Document(indexName = "hotel")
public class HotelDocument {
    
    @Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String name;
    
    @Field(type = FieldType.Keyword)
    private String city;
    
    @Field(type = FieldType.Keyword)
    private String district;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String address;
    
    @Field(type = FieldType.Keyword)
    private String star;
    
    @Field(type = FieldType.Double)
    private BigDecimal rating;
    
    @Field(type = FieldType.Double)
    private BigDecimal price;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String facilities;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String images;
    
    @Field(type = FieldType.Integer)
    private Integer viewCount;
    
    @Field(type = FieldType.Date)
    private LocalDateTime createTime;
}