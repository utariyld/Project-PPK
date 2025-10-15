package com.ukm.ksr.logistics.dto.item;

import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateItemRequest {
    
    private String name;
    private String description;
    private ItemCategory category;
    private ItemStatus status;
    
    @PositiveOrZero(message = "Quantity must be zero or positive")
    private Integer quantity;
    
    @PositiveOrZero(message = "Available quantity must be zero or positive")
    private Integer availableQuantity;
    
    private BigDecimal unitPrice;
    private LocalDate purchaseDate;
    private String supplier;
    private String location;
    private String imageUrl;
    private String notes;
}