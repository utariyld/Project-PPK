package com.ukm.ksr.logistics.dto.item;

import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateItemRequest {
    
    @NotBlank(message = "Item code is required")
    private String itemCode;
    
    @NotBlank(message = "Item name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Category is required")
    private ItemCategory category;
    
    private ItemStatus status = ItemStatus.AVAILABLE;
    
    @PositiveOrZero(message = "Quantity must be zero or positive")
    private Integer quantity = 0;
    
    @PositiveOrZero(message = "Available quantity must be zero or positive")
    private Integer availableQuantity = 0;
    
    private BigDecimal unitPrice;
    private LocalDate purchaseDate;
    private String supplier;
    private String location;
    private String imageUrl;
    private String notes;
}