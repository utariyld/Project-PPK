package com.ukm.ksr.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Item extends BaseEntity {
    
    @Column(name = "item_code", unique = true, nullable = false)
    @NotBlank(message = "Item code is required")
    private String itemCode;
    
    @Column(nullable = false)
    @NotBlank(message = "Item name is required")
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Category is required")
    private ItemCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.AVAILABLE;
    
    @Column(nullable = false)
    @PositiveOrZero(message = "Quantity must be zero or positive")
    private Integer quantity = 0;
    
    @Column(name = "available_quantity", nullable = false)
    @PositiveOrZero(message = "Available quantity must be zero or positive")
    private Integer availableQuantity = 0;
    
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "purchase_date")
    private java.time.LocalDate purchaseDate;
    
    @Column(name = "supplier")
    private String supplier;
    
    @Column(name = "location")
    private String location;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    public boolean isAvailableForBorrowing() {
        return status == ItemStatus.AVAILABLE && availableQuantity > 0;
    }
    
    public void borrowItem(int borrowQuantity) {
        if (borrowQuantity > availableQuantity) {
            throw new IllegalArgumentException("Not enough items available for borrowing");
        }
        this.availableQuantity -= borrowQuantity;
        if (this.availableQuantity == 0) {
            this.status = ItemStatus.BORROWED;
        }
    }
    
    public void returnItem(int returnQuantity) {
        this.availableQuantity += returnQuantity;
        if (this.availableQuantity > 0 && this.status == ItemStatus.BORROWED) {
            this.status = ItemStatus.AVAILABLE;
        }
    }
}