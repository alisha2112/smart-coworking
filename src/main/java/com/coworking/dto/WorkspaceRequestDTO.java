package com.coworking.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class WorkspaceRequestDTO {
    private String name;
    private String type;
    private BigDecimal pricePerHour;
    private Integer capacity;
    private String description;
    private String imageUrl;
    private Map<String, Object> amenities;
}
