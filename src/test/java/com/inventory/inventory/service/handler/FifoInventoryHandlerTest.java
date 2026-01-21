package com.inventory.inventory.service.handler;

import com.inventory.inventory.entity.InventoryBatch;
import com.inventory.inventory.entity.Product;
import com.inventory.inventory.exception.InsufficientInventoryException;
import com.inventory.inventory.repository.InventoryBatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FifoInventoryHandlerTest {
    
    @Mock
    private InventoryBatchRepository batchRepository;
    
    @InjectMocks
    private FifoInventoryHandler fifoInventoryHandler;
    
    private Product testProduct;
    private InventoryBatch batch1;
    private InventoryBatch batch2;
    private InventoryBatch batch3;
    
    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setProductId(1001L);
        testProduct.setProductName("Laptop");
        
        batch1 = new InventoryBatch();
        batch1.setBatchId(1L);
        batch1.setProduct(testProduct);
        batch1.setQuantity(30);
        batch1.setExpiryDate(LocalDate.of(2026, 3, 15));
        
        batch2 = new InventoryBatch();
        batch2.setBatchId(2L);
        batch2.setProduct(testProduct);
        batch2.setQuantity(50);
        batch2.setExpiryDate(LocalDate.of(2026, 6, 20));
        
        batch3 = new InventoryBatch();
        batch3.setBatchId(3L);
        batch3.setProduct(testProduct);
        batch3.setQuantity(20);
        batch3.setExpiryDate(LocalDate.of(2026, 9, 10));
    }
    
    @Test
    void testGetBatchesSortedByExpiry() {
        when(batchRepository.findByProduct_ProductIdOrderByExpiryDateAsc(1001L))
            .thenReturn(Arrays.asList(batch1, batch2, batch3));
        
        List<InventoryBatch> result = fifoInventoryHandler.getBatchesSortedByExpiry(1001L);
        
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1L, result.get(0).getBatchId());
        assertEquals(2L, result.get(1).getBatchId());
        assertEquals(3L, result.get(2).getBatchId());
        
        verify(batchRepository).findByProduct_ProductIdOrderByExpiryDateAsc(1001L);
    }
    
    @Test
    void testUpdateInventory_SingleBatchSufficient() {
        when(batchRepository.findAvailableBatchesByProductId(1001L))
            .thenReturn(Arrays.asList(batch1, batch2, batch3));
        when(batchRepository.save(any(InventoryBatch.class))).thenReturn(batch1);
        
        fifoInventoryHandler.updateInventory(1001L, 20);
        
        assertEquals(10, batch1.getQuantity());
        verify(batchRepository).save(batch1);
        verify(batchRepository, times(1)).save(any(InventoryBatch.class));
    }
    
    @Test
    void testUpdateInventory_MultipleBatchesNeeded() {
        when(batchRepository.findAvailableBatchesByProductId(1001L))
            .thenReturn(Arrays.asList(batch1, batch2, batch3));
        when(batchRepository.save(any(InventoryBatch.class)))
            .thenReturn(batch1, batch2);
        
        fifoInventoryHandler.updateInventory(1001L, 60);
        
        assertEquals(0, batch1.getQuantity());
        assertEquals(20, batch2.getQuantity());
        verify(batchRepository, times(2)).save(any(InventoryBatch.class));
    }
    
    @Test
    void testUpdateInventory_ExactQuantityMatch() {
        when(batchRepository.findAvailableBatchesByProductId(1001L))
            .thenReturn(Arrays.asList(batch1, batch2, batch3));
        when(batchRepository.save(any(InventoryBatch.class)))
            .thenReturn(batch1, batch2, batch3);
        
        fifoInventoryHandler.updateInventory(1001L, 100);
        
        assertEquals(0, batch1.getQuantity());
        assertEquals(0, batch2.getQuantity());
        assertEquals(0, batch3.getQuantity());
        verify(batchRepository, times(3)).save(any(InventoryBatch.class));
    }
    
    @Test
    void testUpdateInventory_InsufficientInventory() {
        when(batchRepository.findAvailableBatchesByProductId(1001L))
            .thenReturn(Arrays.asList(batch1, batch2));
        
        assertThrows(InsufficientInventoryException.class, 
            () -> fifoInventoryHandler.updateInventory(1001L, 150));
    }
    
    @Test
    void testUpdateInventory_NoInventoryAvailable() {
        when(batchRepository.findAvailableBatchesByProductId(1001L))
            .thenReturn(Collections.emptyList());
        
        assertThrows(InsufficientInventoryException.class, 
            () -> fifoInventoryHandler.updateInventory(1001L, 10));
    }
    
    @Test
    void testGetTotalAvailableQuantity() {
        when(batchRepository.getTotalQuantityByProductId(1001L)).thenReturn(100);
        
        Integer result = fifoInventoryHandler.getTotalAvailableQuantity(1001L);
        
        assertEquals(100, result);
        verify(batchRepository).getTotalQuantityByProductId(1001L);
    }
    
    @Test
    void testGetTotalAvailableQuantity_NullResult() {
        when(batchRepository.getTotalQuantityByProductId(1001L)).thenReturn(null);
        
        Integer result = fifoInventoryHandler.getTotalAvailableQuantity(1001L);
        
        assertEquals(0, result);
        verify(batchRepository).getTotalQuantityByProductId(1001L);
    }
}
