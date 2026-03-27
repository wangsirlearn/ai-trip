package com.trip.search.entity;

import lombok.Data;

@Data
public class SearchDocument {
    private Long id;
    private String type;
    private String title;
    private String content;
    private String city;
    private Double rating;
    private Double price;
}