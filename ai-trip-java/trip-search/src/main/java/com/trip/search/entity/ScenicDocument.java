package com.trip.search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景点ES文档实体
 * 
 * ES索引结构说明：
 * - name: 景点名称，使用ik_max_word分词，支持中文全文检索
 * - city: 城市，keyword类型用于精确查询和聚合
 * - address: 地址，ik_max_word分词
 * - level: 景点级别（5A/4A/3A等），keyword类型
 * - description: 景点简介，ik_max_word分词
 * - openingHours: 开放时间，keyword类型
 * - rating: 评分，double类型
 * - ticketPrice: 门票价格，double类型
 * - images: 图片列表，文本类型
 * - viewCount: 浏览次数，用于热词排行排序
 * - createTime: 创建时间，date类型
 */
@Data
@Document(indexName = "scenic")
public class ScenicDocument {
    
    @Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String name;
    
    @Field(type = FieldType.Keyword)
    private String city;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String address;
    
    @Field(type = FieldType.Keyword)
    private String level;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String description;
    
    @Field(type = FieldType.Keyword)
    private String openingHours;
    
    @Field(type = FieldType.Double)
    private BigDecimal rating;
    
    @Field(type = FieldType.Double)
    private BigDecimal ticketPrice;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String images;
    
    @Field(type = FieldType.Integer)
    private Integer viewCount;
    
    @Field(type = FieldType.Date)
    private LocalDateTime createTime;
}