package com.coworking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class WorkspaceRequestDTO {
    @NotBlank(message = "Назва не може бути порожньою")
    private String name;

    @NotBlank(message = "Тип кімнати є обов'язковим")
    private String type;

    @NotNull(message = "Вкажіть ціну")
    @Min(value = 0, message = "Ціна не може бути від'ємною")
    private BigDecimal pricePerHour;

    @NotNull(message = "Вкажіть місткість")
    @Min(value = 1, message = "Місткість має бути мінімум 1 людина")
    private Integer capacity;

    private String description;
    private String imageUrl;
    private Map<String, Object> amenities;
}
