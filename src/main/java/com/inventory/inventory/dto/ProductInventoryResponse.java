package com.inventory.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for product inventory with nested batches
 * 
 * Structure:
 * {
 *   "productId": 1001,
 *   "productName": "Laptop", 
 *   "batches": [
 *     {
 *       "batchId": 1,
 *       "quantity": 50,
 *       "expiryDate": "2025-12-31"
 *     }
 *   ]
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductInventoryResponse {
    
    private Long productId;
    private String productName;
    private List<BatchInfo> batches;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchInfo {
        private Long batchId;
        private Integer quantity;
        private LocalDate expiryDate;
    }
}
