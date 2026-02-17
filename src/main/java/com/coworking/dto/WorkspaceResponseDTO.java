package com.coworking.dto;

import com.coworking.model.document.Review;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceResponseDTO {
    private Long id;
    private String name;
    private String type;
    private BigDecimal pricePerHour;
    private Integer capacity;
    private String description;
    private String imageUrl;
    private Map<String, Object> amenities;
    private Double averageRating;
    private Integer reviewCount;
    private List<Review> reviews;
}
