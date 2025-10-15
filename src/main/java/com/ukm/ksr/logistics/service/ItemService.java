package com.ukm.ksr.logistics.service;

import com.ukm.ksr.logistics.dto.item.CreateItemRequest;
import com.ukm.ksr.logistics.dto.item.ItemDto;
import com.ukm.ksr.logistics.dto.item.UpdateItemRequest;
import com.ukm.ksr.logistics.entity.Item;
import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import com.ukm.ksr.logistics.exception.BadRequestException;
import com.ukm.ksr.logistics.exception.ResourceNotFoundException;
import com.ukm.ksr.logistics.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemService {
    
    private final ItemRepository itemRepository;
    
    @Transactional
    public ItemDto createItem(CreateItemRequest request) {
        // Check if item code already exists
        if (itemRepository.existsByItemCode(request.getItemCode())) {
            throw new BadRequestException("Item code already exists: " + request.getItemCode());
        }
        
        Item item = new Item();
        item.setItemCode(request.getItemCode());
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setCategory(request.getCategory());
        item.setStatus(request.getStatus());
        item.setQuantity(request.getQuantity());
        item.setAvailableQuantity(request.getAvailableQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setPurchaseDate(request.getPurchaseDate());
        item.setSupplier(request.getSupplier());
        item.setLocation(request.getLocation());
        item.setImageUrl(request.getImageUrl());
        item.setNotes(request.getNotes());
        
        Item savedItem = itemRepository.save(item);
        log.info("Item created: {} - {}", savedItem.getItemCode(), savedItem.getName());
        
        return mapToItemDto(savedItem);
    }
    
    @Transactional
    public ItemDto updateItem(Long id, UpdateItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
        
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        
        if (request.getName() != null) {
            item.setName(request.getName());
        }
        if (request.getDescription() != null) {
            item.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            item.setCategory(request.getCategory());
        }
        if (request.getStatus() != null) {
            item.setStatus(request.getStatus());
        }
        if (request.getQuantity() != null) {
            item.setQuantity(request.getQuantity());
        }
        if (request.getAvailableQuantity() != null) {
            item.setAvailableQuantity(request.getAvailableQuantity());
        }
        if (request.getUnitPrice() != null) {
            item.setUnitPrice(request.getUnitPrice());
        }
        if (request.getPurchaseDate() != null) {
            item.setPurchaseDate(request.getPurchaseDate());
        }
        if (request.getSupplier() != null) {
            item.setSupplier(request.getSupplier());
        }
        if (request.getLocation() != null) {
            item.setLocation(request.getLocation());
        }
        if (request.getImageUrl() != null) {
            item.setImageUrl(request.getImageUrl());
        }
        if (request.getNotes() != null) {
            item.setNotes(request.getNotes());
        }
        
        Item updatedItem = itemRepository.save(item);
        log.info("Item updated: {} - {}", updatedItem.getItemCode(), updatedItem.getName());
        
        return mapToItemDto(updatedItem);
    }
    
    @Transactional
    public void deleteItem(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
        
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        
        item.markAsDeleted();
        itemRepository.save(item);
        
        log.info("Item deleted: {} - {}", item.getItemCode(), item.getName());
    }
    
    public ItemDto getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
        
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        
        return mapToItemDto(item);
    }
    
    public ItemDto getItemByCode(String itemCode) {
        Item item = itemRepository.findByItemCode(itemCode)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with code: " + itemCode));
        
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Item not found with code: " + itemCode);
        }
        
        return mapToItemDto(item);
    }
    
    public Page<ItemDto> getAllItems(Pageable pageable) {
        return itemRepository.findAllActive(pageable)
                .map(this::mapToItemDto);
    }
    
    public Page<ItemDto> searchItems(String keyword, Pageable pageable) {
        return itemRepository.searchItems(keyword, pageable)
                .map(this::mapToItemDto);
    }
    
    public Page<ItemDto> searchItemsByCategory(String keyword, ItemCategory category, Pageable pageable) {
        return itemRepository.searchItemsByCategory(keyword, category, pageable)
                .map(this::mapToItemDto);
    }
    
    public List<ItemDto> getItemsByCategory(ItemCategory category) {
        return itemRepository.findByCategory(category)
                .stream()
                .map(this::mapToItemDto)
                .collect(Collectors.toList());
    }
    
    public List<ItemDto> getItemsByStatus(ItemStatus status) {
        return itemRepository.findByStatus(status)
                .stream()
                .map(this::mapToItemDto)
                .collect(Collectors.toList());
    }
    
    public List<ItemDto> getAvailableItems() {
        return itemRepository.findAvailableItems()
                .stream()
                .map(this::mapToItemDto)
                .collect(Collectors.toList());
    }
    
    private ItemDto mapToItemDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setItemCode(item.getItemCode());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setCategory(item.getCategory());
        dto.setStatus(item.getStatus());
        dto.setQuantity(item.getQuantity());
        dto.setAvailableQuantity(item.getAvailableQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setPurchaseDate(item.getPurchaseDate());
        dto.setSupplier(item.getSupplier());
        dto.setLocation(item.getLocation());
        dto.setImageUrl(item.getImageUrl());
        dto.setNotes(item.getNotes());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());
        return dto;
    }
}