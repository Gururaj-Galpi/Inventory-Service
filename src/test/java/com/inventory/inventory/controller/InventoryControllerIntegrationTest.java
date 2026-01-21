package com.inventory.inventory.controller;

import com.inventory.inventory.dto.InventoryUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testGetInventoryBatches_Success() throws Exception {
        mockMvc.perform(get("/inventory/1001"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.productId").value(1001))
            .andExpect(jsonPath("$.productName").value("Laptop"))
            .andExpect(jsonPath("$.batches", hasSize(greaterThan(0))))
            .andExpect(jsonPath("$.batches[0].batchId").exists())
            .andExpect(jsonPath("$.batches[0].quantity").exists())
            .andExpect(jsonPath("$.batches[0].expiryDate").exists());
    }
    
    @Test
    void testGetInventoryBatches_ProductNotFound() throws Exception {
        mockMvc.perform(get("/inventory/9999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value(containsString("not found")));
    }
    
    @Test
    void testUpdateInventory_Success() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 10);
        
        mockMvc.perform(post("/inventory/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value(containsString("successfully")))
            .andExpect(jsonPath("$.remainingQuantity").exists());
    }
    
    @Test
    void testUpdateInventory_ValidationError() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(null, -10);
        
        mockMvc.perform(post("/inventory/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    void testUpdateInventory_ProductNotFound() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(9999L, 10);
        
        mockMvc.perform(post("/inventory/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value(containsString("not found")));
    }
}
