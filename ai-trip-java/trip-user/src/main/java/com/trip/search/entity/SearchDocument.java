package com.trip.search.entity;

public class SearchDocument {
    private Long id;
    private String type;
    private String title;
    private String content;
    private String city;
    private Double rating;
    private Double price;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
