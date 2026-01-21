package com.inventory.inventory.service.handler;

import com.inventory.inventory.entity.InventoryBatch;

import java.util.List;

public interface InventoryHandler {
    
    List<InventoryBatch> getBatchesSortedByExpiry(Long productId);
    
    void updateInventory(Long productId, Integer quantity);
    
    Integer getTotalAvailableQuantity(Long productId);
}
