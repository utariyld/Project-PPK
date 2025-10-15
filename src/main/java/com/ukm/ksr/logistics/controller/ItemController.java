package com.ukm.ksr.logistics.controller;

import com.ukm.ksr.logistics.dto.item.CreateItemRequest;
import com.ukm.ksr.logistics.dto.item.ItemDto;
import com.ukm.ksr.logistics.dto.item.UpdateItemRequest;
import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import com.ukm.ksr.logistics.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Item Management", description = "Inventory item management APIs")
public class ItemController {
    
    private final ItemService itemService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Create new item", description = "Create a new inventory item (Admin/Logistics Officer only)")
    public ResponseEntity<ItemDto> createItem(@Valid @RequestBody CreateItemRequest request) {
        ItemDto createdItem = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Update item", description = "Update an existing inventory item (Admin/Logistics Officer only)")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long id, @Valid @RequestBody UpdateItemRequest request) {
        ItemDto updatedItem = itemService.updateItem(id, request);
        return ResponseEntity.ok(updatedItem);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Delete item", description = "Delete an inventory item (Admin/Logistics Officer only)")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID", description = "Get inventory item details by ID")
    public ResponseEntity<ItemDto> getItemById(@PathVariable Long id) {
        ItemDto item = itemService.getItemById(id);
        return ResponseEntity.ok(item);
    }
    
    @GetMapping("/code/{itemCode}")
    @Operation(summary = "Get item by code", description = "Get inventory item details by item code")
    public ResponseEntity<ItemDto> getItemByCode(@PathVariable String itemCode) {
        ItemDto item = itemService.getItemByCode(itemCode);
        return ResponseEntity.ok(item);
    }
    
    @GetMapping
    @Operation(summary = "Get all items", description = "Get all inventory items with pagination")
    public ResponseEntity<Page<ItemDto>> getAllItems(Pageable pageable) {
        Page<ItemDto> items = itemService.getAllItems(pageable);
        return ResponseEntity.ok(items);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search items", description = "Search inventory items by keyword")
    public ResponseEntity<Page<ItemDto>> searchItems(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<ItemDto> items = itemService.searchItems(keyword, pageable);
        return ResponseEntity.ok(items);
    }
    
    @GetMapping("/search/category")
    @Operation(summary = "Search items by category", description = "Search inventory items by keyword within a specific category")
    public ResponseEntity<Page<ItemDto>> searchItemsByCategory(
            @RequestParam String keyword,
            @RequestParam ItemCategory category,
            Pageable pageable) {
        Page<ItemDto> items = itemService.searchItemsByCategory(keyword, category, pageable);
        return ResponseEntity.ok(items);
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "Get items by category", description = "Get all items in a specific category")
    public ResponseEntity<List<ItemDto>> getItemsByCategory(@PathVariable ItemCategory category) {
        List<ItemDto> items = itemService.getItemsByCategory(category);
        return ResponseEntity.ok(items);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get items by status", description = "Get all items with a specific status")
    public ResponseEntity<List<ItemDto>> getItemsByStatus(@PathVariable ItemStatus status) {
        List<ItemDto> items = itemService.getItemsByStatus(status);
        return ResponseEntity.ok(items);
    }
    
    @GetMapping("/available")
    @Operation(summary = "Get available items", description = "Get all items that are available for borrowing")
    public ResponseEntity<List<ItemDto>> getAvailableItems() {
        List<ItemDto> items = itemService.getAvailableItems();
        return ResponseEntity.ok(items);
    }
}