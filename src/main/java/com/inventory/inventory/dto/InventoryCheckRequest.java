package com.inventory.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for checking inventory availability
 * Used by other services to communicate with Inventory Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckRequest {
    
    @NotNull(message = "Product ID is required")
    private Long productId;
    
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
}
