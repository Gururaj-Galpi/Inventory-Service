package com.inventory.inventory.service;

import com.inventory.inventory.dto.InventoryCheckRequest;
import com.inventory.inventory.dto.InventoryCheckResponse;
import com.inventory.inventory.dto.InventoryUpdateRequest;
import com.inventory.inventory.dto.InventoryUpdateResponse;
import com.inventory.inventory.dto.ProductInventoryResponse;
import com.inventory.inventory.entity.InventoryBatch;
import com.inventory.inventory.exception.InsufficientInventoryException;
import com.inventory.inventory.exception.ResourceNotFoundException;
import com.inventory.inventory.repository.ProductRepository;
import com.inventory.inventory.service.handler.InventoryHandler;
import com.inventory.inventory.service.handler.InventoryHandlerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryHandlerFactory handlerFactory;

    @Transactional(readOnly = true)
    public ProductInventoryResponse getBatchesSortedByExpiry(Long productId) {
        log.info("Fetching batches sorted by expiry date for product ID: {}", productId);

        if (!productRepository.existsByProductId(productId)) {
            throw new ResourceNotFoundException("Product not found with ID: " + productId);
        }

        /*
         * Factory Pattern: Get appropriate inventory handler strategy
         * This demonstrates extensibility - new strategies can be added without modifying this code
         * Available strategies: "fifoInventoryHandler", "lifoInventoryHandler"
         */
        InventoryHandler handler = handlerFactory.getHandler("fifoInventoryHandler");
        List<InventoryBatch> batches = handler.getBatchesSortedByExpiry(productId);

        // Get product name from the first batch (all batches belong to same product)
        String productName = batches.isEmpty() ? "Unknown" : batches.get(0).getProduct().getProductName();

        // Convert batches to BatchInfo
        List<ProductInventoryResponse.BatchInfo> batchInfos = batches.stream()
                .map(batch -> new ProductInventoryResponse.BatchInfo(
                        batch.getBatchId(),
                        batch.getQuantity(),
                        batch.getExpiryDate()
                ))
                .collect(Collectors.toList());

        ProductInventoryResponse response = new ProductInventoryResponse(
                productId,
                productName,
                batchInfos
        );

        log.info("Successfully fetched {} batches for product ID: {}", batchInfos.size(), productId);
        return response;
    }

    @Transactional
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest inventoryUpdateRequest) {
        log.info("Processing inventory update inventoryUpdateRequest: {}", inventoryUpdateRequest);

        Long productId = inventoryUpdateRequest.getProductId();
        Integer quantity = inventoryUpdateRequest.getQuantity();

        if (!productRepository.existsByProductId(productId)) {
            throw new ResourceNotFoundException("Product not found with ID: " + productId);
        }
        
         /*
         Factory Pattern: Get appropriate inventory handler strategy for to update the inventory
         Strategy can be easily switched or extended without changing business logic
         Example: Use "lifoInventoryHandler" for non-perishable goods management
         */
        InventoryHandler handler = handlerFactory.getHandler("fifoInventoryHandler");

        Integer availableQuantity = handler.getTotalAvailableQuantity(productId);
        log.debug("Available quantity before update: {}", availableQuantity);

        /* Additional safety check: Verify sufficient quantity before update*/
        if (availableQuantity < quantity) {
            log.warn("Insufficient inventory for product ID: {}. Required: {}, Available: {}", 
                    productId, quantity, availableQuantity);
            throw new InsufficientInventoryException(
                String.format("Insufficient inventory for product ID: %d. Required: %d, Available: %d", 
                        productId, quantity, availableQuantity));
        }

        /* Update of inventory - only proceed if sufficient quantity available */
        handler.updateInventory(productId, quantity);

        Integer remainingQuantity = handler.getTotalAvailableQuantity(productId);
        log.debug("Remaining quantity after update: {}", remainingQuantity);

        InventoryUpdateResponse response = new InventoryUpdateResponse(
                true,
                "Inventory updated successfully for product ID: " + productId,
                remainingQuantity
        );

        log.info("Successfully updated inventory for product ID: {}. Remaining quantity: {}",
                productId, remainingQuantity);
        return response;
    }
    
    /**
     * Check inventory availability for a product
     * Used by other services to communicate with Inventory Service
     */
    @Transactional(readOnly = true)
    public InventoryCheckResponse checkAvailability(InventoryCheckRequest request) {
        log.info("Checking inventory availability for product ID: {}, quantity: {}", 
                request.getProductId(), request.getQuantity());
        
        Long productId = request.getProductId();
        Integer quantity = request.getQuantity();
        
        if (!productRepository.existsByProductId(productId)) {
            log.warn("Product not found for availability check: {}", productId);
            return InventoryCheckResponse.productNotFound(productId, quantity);
        }
        
        /*
         * Factory Pattern: Get appropriate inventory handler strategy for availability check
         * Strategy can be easily switched or extended without changing business logic
         */
        InventoryHandler handler = handlerFactory.getHandler("fifoInventoryHandler");
        
        Integer availableQuantity = handler.getTotalAvailableQuantity(productId);
        log.debug("Available quantity for product ID: {} = {}", productId, availableQuantity);
        
        if (availableQuantity >= quantity) {
            log.info("Inventory available for product ID: {}. Required: {}, Available: {}", 
                    productId, quantity, availableQuantity);
            return InventoryCheckResponse.available(productId, quantity, availableQuantity);
        } else {
            log.warn("Insufficient inventory for product ID: {}. Required: {}, Available: {}", 
                    productId, quantity, availableQuantity);
            return InventoryCheckResponse.unavailable(productId, quantity, availableQuantity);
        }
    }
    
    /**
     * Reserve stock for a product (same as updateInventory but with different naming for clarity)
     * Used by other services to communicate with Inventory Service
     */
    @Transactional
    public InventoryUpdateResponse reserveStock(InventoryUpdateRequest request) {
        log.info("Reserving stock for product ID: {}, quantity: {}", 
                request.getProductId(), request.getQuantity());
        
        // Use the existing updateInventory method
        return updateInventory(request);
    }
}
