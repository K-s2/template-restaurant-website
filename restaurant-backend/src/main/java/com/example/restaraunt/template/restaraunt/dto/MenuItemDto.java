package com.example.restaraunt.template.restaraunt.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MenuItemDto {
    public Long id;
    public String name;
    public String description;
    public BigDecimal price;
    public String category;
    public String imageUrl;
    public Boolean isAvailable;
    public Integer cookingTimeMinutes;
    public LocalDateTime createdAt;

    public MenuItemDto(Long id, String name, String description, BigDecimal price, String category, String imageUrl, Boolean isAvailable, Integer cookingTimeMinutes, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
        this.cookingTimeMinutes = cookingTimeMinutes;
        this.createdAt = createdAt;
    }
}
