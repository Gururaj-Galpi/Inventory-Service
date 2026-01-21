package com.inventory.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for inventory availability check
 * Used by other services to communicate with Inventory Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckResponse {
    
    private boolean available;
    private String message;
    private Integer availableQuantity;
    private Integer requestedQuantity;
    private Long productId;
    
    public static InventoryCheckResponse available(Long productId, Integer requestedQuantity, Integer availableQuantity) {
        return new InventoryCheckResponse(
            true,
            "Inventory available for product ID: " + productId,
            availableQuantity,
            requestedQuantity,
            productId
        );
    }
    
    public static InventoryCheckResponse unavailable(Long productId, Integer requestedQuantity, Integer availableQuantity) {
        return new InventoryCheckResponse(
            false,
            "Insufficient inventory for product ID: " + productId + ". Required: " + requestedQuantity + ", Available: " + availableQuantity,
            availableQuantity,
            requestedQuantity,
            productId
        );
    }
    
    public static InventoryCheckResponse productNotFound(Long productId, Integer requestedQuantity) {
        return new InventoryCheckResponse(
            false,
            "Product not found with ID: " + productId,
            0,
            requestedQuantity,
            productId
        );
    }
}
