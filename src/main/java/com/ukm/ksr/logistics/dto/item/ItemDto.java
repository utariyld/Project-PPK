package com.ukm.ksr.logistics.dto.item;

import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ItemDto {
    
    private Long id;
    private String itemCode;
    private String name;
    private String description;
    private ItemCategory category;
    private ItemStatus status;
    private Integer quantity;
    private Integer availableQuantity;
    private BigDecimal unitPrice;
    private LocalDate purchaseDate;
    private String supplier;
    private String location;
    private String imageUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}