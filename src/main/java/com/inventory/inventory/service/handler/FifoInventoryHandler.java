package com.inventory.inventory.service.handler;

import com.inventory.inventory.entity.InventoryBatch;
import com.inventory.inventory.exception.InsufficientInventoryException;
import com.inventory.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component("fifoInventoryHandler")
@RequiredArgsConstructor
@Slf4j
public class FifoInventoryHandler implements InventoryHandler {
    
    private final InventoryBatchRepository batchRepository;
    
    @Override
    public List<InventoryBatch> getBatchesSortedByExpiry(Long productId) {
        log.debug("Fetching batches sorted by expiry date for product ID: {}", productId);
        return batchRepository.findByProduct_ProductIdOrderByExpiryDateAsc(productId);
    }
    
    @Override
    @Transactional
    public void updateInventory(Long productId, Integer quantity) {
        log.info("Updating inventory for product ID: {} with quantity: {}", productId, quantity);
        List<InventoryBatch> availableBatches = batchRepository.findAvailableBatchesByProductId(productId);
        
        if (availableBatches.isEmpty()) {
            throw new InsufficientInventoryException("No inventory available for product ID: " + productId);
        }
        
        int quantityToDeduct = quantity;
        for (InventoryBatch batch : availableBatches) {
            if (quantityToDeduct <= 0) {
                break;
            }
            
            int batchQuantity = batch.getQuantity();
            if (batchQuantity >= quantityToDeduct) {
                /* Current batch can fulfill the entire remaining order. */

                batch.setQuantity(batchQuantity - quantityToDeduct);
                batchRepository.save(batch);
                log.debug("Deducted {} from batch ID: {}. Remaining in batch: {}", quantityToDeduct, batch.getBatchId(), batch.getQuantity());
                quantityToDeduct = 0; /* Order fulfilled, nothing more needed.*/
            } else {
                /* Current batch is insufficient, use it completely.*/
                batch.setQuantity(0); /* We can Deplete this batch entirely, because now it has 0 products.*/
                batchRepository.save(batch);
                quantityToDeduct -= batchQuantity; /* Still I needed more from other batches from the product.*/
                log.debug("Depleted batch ID: {}. Remaining quantity to deduct: {}", batch.getBatchId(), quantityToDeduct);
            }
        }
        
        if (quantityToDeduct > 0) {
            throw new InsufficientInventoryException(
                "Insufficient inventory for product ID: " + productId + ". Required: " + quantity + ", Available: " + (quantity - quantityToDeduct)
            );
        }
        log.info("Successfully updated inventory for product ID: {}", productId);
    }
    
    @Override
    public Integer getTotalAvailableQuantity(Long productId) {
        log.debug("Calculating total available quantity for product ID: {}", productId);
        Integer total = batchRepository.getTotalQuantityByProductId(productId);
        return total != null ? total : 0;
    }
}
