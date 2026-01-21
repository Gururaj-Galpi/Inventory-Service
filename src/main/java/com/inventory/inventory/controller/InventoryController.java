package com.inventory.inventory.controller;

import com.inventory.inventory.dto.InventoryCheckRequest;
import com.inventory.inventory.dto.InventoryCheckResponse;
import com.inventory.inventory.dto.InventoryUpdateRequest;
import com.inventory.inventory.dto.InventoryUpdateResponse;
import com.inventory.inventory.dto.ProductInventoryResponse;
import com.inventory.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory Management", description = "APIs for managing product inventory and batches")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory by product ID", 
               description = "Returns product inventory with batches sorted by expiry date")
    public ResponseEntity<ProductInventoryResponse> getInventoryBatches(@PathVariable Long productId) {
        log.info("REST request to get inventory batches for product ID: {}", productId);

        ProductInventoryResponse response = inventoryService.getBatchesSortedByExpiry(productId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/update")
    @Operation(summary = "Update inventory after order", 
               description = "Updates inventory after an order is placed using FIFO strategy")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(
            @Valid @RequestBody InventoryUpdateRequest inventoryUpdateRequest) {
        log.info("REST inventoryUpdateRequest to update inventory: {}", inventoryUpdateRequest);
        
        InventoryUpdateResponse response = inventoryService.updateInventory(inventoryUpdateRequest);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/check-availability")
    @Operation(summary = "Check inventory availability", 
               description = "Check if sufficient inventory is available for a product. Used by other services to communicate with Inventory Service.")
    public ResponseEntity<InventoryCheckResponse> checkAvailability(@Valid @RequestBody InventoryCheckRequest request) {
        log.info("REST request to check inventory availability: {}", request);
        
        InventoryCheckResponse response = inventoryService.checkAvailability(request);
        return ResponseEntity.ok(response);
    }
}
