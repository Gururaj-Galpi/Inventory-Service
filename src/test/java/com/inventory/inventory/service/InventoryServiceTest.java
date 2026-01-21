package com.inventory.inventory.service;

import com.inventory.inventory.dto.InventoryBatchDTO;
import com.inventory.inventory.dto.InventoryUpdateRequest;
import com.inventory.inventory.dto.InventoryUpdateResponse;
import com.inventory.inventory.dto.ProductInventoryResponse;
import com.inventory.inventory.entity.InventoryBatch;
import com.inventory.inventory.entity.Product;
import com.inventory.inventory.exception.InsufficientInventoryException;
import com.inventory.inventory.exception.ResourceNotFoundException;
import com.inventory.inventory.repository.InventoryBatchRepository;
import com.inventory.inventory.repository.ProductRepository;
import com.inventory.inventory.service.handler.InventoryHandler;
import com.inventory.inventory.service.handler.InventoryHandlerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private InventoryBatchRepository batchRepository;
    
    @Mock
    private InventoryHandlerFactory handlerFactory;
    
    @Mock
    private InventoryHandler inventoryHandler;
    
    @InjectMocks
    private InventoryService inventoryService;
    
    private Product testProduct;
    private InventoryBatch testBatch1;
    private InventoryBatch testBatch2;
    
    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setProductId(1001L);
        testProduct.setProductName("Laptop");
        
        testBatch1 = new InventoryBatch();
        testBatch1.setBatchId(1L);
        testBatch1.setProduct(testProduct);
        testBatch1.setQuantity(50);
        testBatch1.setExpiryDate(LocalDate.of(2026, 6, 25));
        
        testBatch2 = new InventoryBatch();
        testBatch2.setBatchId(2L);
        testBatch2.setProduct(testProduct);
        testBatch2.setQuantity(30);
        testBatch2.setExpiryDate(LocalDate.of(2026, 8, 15));
    }
    
    @Test
    void testGetBatchesSortedByExpiry_Success() {
        when(productRepository.existsByProductId(1001L)).thenReturn(true);
        when(handlerFactory.getHandler(anyString())).thenReturn(inventoryHandler);
        when(inventoryHandler.getBatchesSortedByExpiry(1001L))
            .thenReturn(Arrays.asList(testBatch1, testBatch2));
        
        ProductInventoryResponse result = inventoryService.getBatchesSortedByExpiry(1001L);
        
        assertNotNull(result);
        assertEquals(1001L, result.getProductId());
        assertEquals("Laptop", result.getProductName());
        assertEquals(2, result.getBatches().size());
        assertEquals(1L, result.getBatches().get(0).getBatchId());
        assertEquals(50, result.getBatches().get(0).getQuantity());
        
        verify(productRepository).existsByProductId(1001L);
        verify(inventoryHandler).getBatchesSortedByExpiry(1001L);
    }
    
    @Test
    void testGetBatchesSortedByExpiry_ProductNotFound() {
        when(productRepository.existsByProductId(999L)).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, 
            () -> inventoryService.getBatchesSortedByExpiry(999L));
        
        verify(productRepository).existsByProductId(999L);
        verify(inventoryHandler, never()).getBatchesSortedByExpiry(anyLong());
    }
    
    @Test
    void testUpdateInventory_Success() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 20);
        
        when(productRepository.existsByProductId(1001L)).thenReturn(true);
        when(handlerFactory.getHandler(anyString())).thenReturn(inventoryHandler);
        when(inventoryHandler.getTotalAvailableQuantity(1001L)).thenReturn(80, 60);
        doNothing().when(inventoryHandler).updateInventory(1001L, 20);
        
        InventoryUpdateResponse result = inventoryService.updateInventory(request);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(60, result.getRemainingQuantity());
        assertTrue(result.getMessage().contains("successfully"));
        
        verify(productRepository).existsByProductId(1001L);
        verify(inventoryHandler).updateInventory(1001L, 20);
        verify(inventoryHandler, times(2)).getTotalAvailableQuantity(1001L);
    }
    
    @Test
    void testUpdateInventory_ProductNotFound() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(999L, 20);
        
        when(productRepository.existsByProductId(999L)).thenReturn(false);
        
        assertThrows(ResourceNotFoundException.class, 
            () -> inventoryService.updateInventory(request));
        
        verify(productRepository).existsByProductId(999L);
        verify(inventoryHandler, never()).updateInventory(anyLong(), anyInt());
    }
    
    @Test
    void testUpdateInventory_InsufficientInventory() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 100);
        
        when(productRepository.existsByProductId(1001L)).thenReturn(true);
        when(handlerFactory.getHandler(anyString())).thenReturn(inventoryHandler);
        when(inventoryHandler.getTotalAvailableQuantity(1001L)).thenReturn(50);
        
        assertThrows(InsufficientInventoryException.class, 
            () -> inventoryService.updateInventory(request));
        
        // Verify that updateInventory is NOT called due to safety check
        verify(inventoryHandler, never()).updateInventory(1001L, 100);
    }
}
