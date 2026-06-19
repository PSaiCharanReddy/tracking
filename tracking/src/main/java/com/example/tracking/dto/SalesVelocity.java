package com.example.tracking.dto;

import lombok.Data;

@Data
public class SalesVelocity {
    private Long storeId;
    private String storeName;
    private Long productId;
    private String productName;
    private Double averageDailySales;
    private Double standardDeviation;
    private Double currentVelocity;
    private String velocityTrend;
    private Integer daysOfStock;
}
