# Service-to-Service Communication Guide

This document describes how other services can communicate with the Inventory Service to check availability and update stock.

## 📡 Available APIs for Service Communication

### 1. Check Inventory Availability
**Endpoint:** `POST /inventory/check-availability`

**Purpose:** Check if sufficient inventory is available before processing an order or reservation.

**Request:**
```json
{
  "productId": 1001,
  "quantity": 10
}
```

**Response (Available):**
```json
{
  "available": true,
  "message": "Inventory available for product ID: 1001",
  "availableQuantity": 68,
  "requestedQuantity": 10,
  "productId": 1001
}
```

**Response (Not Available):**
```json
{
  "available": false,
  "message": "Insufficient inventory for product ID: 1001. Required: 100, Available: 68",
  "availableQuantity": 68,
  "requestedQuantity": 100,
  "productId": 1001
}
```

**Response (Product Not Found):**
```json
{
  "available": false,
  "message": "Product not found with ID: 9999",
  "availableQuantity": 0,
  "requestedQuantity": 10,
  "productId": 9999
}
```
## 🔄 Recommended Workflow

### Step 1: Check Availability
```bash
curl -X POST http://localhost:8081/inventory/check-availability \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'
```

### Step 2: Reserve Stock (if available)
```bash
curl -X POST http://localhost:8081/inventory/reserve-stock \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'
```

## 💡 Use Cases

### Order Service Integration
```java
// Order Service Example
public class OrderService {
    
    public boolean processOrder(Order order) {
        // Step 1: Check availability
        InventoryCheckRequest checkRequest = new InventoryCheckRequest(
            order.getProductId(), order.getQuantity());
        
        InventoryCheckResponse availability = inventoryServiceClient.checkAvailability(checkRequest);
        
        if (!availability.isAvailable()) {
            return false; // Insufficient inventory
        }
        
        // Step 2: Reserve stock
        InventoryUpdateRequest reserveRequest = new InventoryUpdateRequest(
            order.getProductId(), order.getQuantity());
        
        InventoryUpdateResponse reservation = inventoryServiceClient.reserveStock(reserveRequest);
        
        return reservation.isSuccess();
    }
}
```

### Cart Service Integration
```java
// Cart Service Example
public class CartService {
    
    public boolean validateCart(Cart cart) {
        for (CartItem item : cart.getItems()) {
            InventoryCheckRequest request = new InventoryCheckRequest(
                item.getProductId(), item.getQuantity());
            
            InventoryCheckResponse response = inventoryServiceClient.checkAvailability(request);
            
            if (!response.isAvailable()) {
                // Remove item from cart or show warning
                item.setAvailable(false);
                item.setAvailableQuantity(response.getAvailableQuantity());
            }
        }
        return true;
    }
}
```

## 🔧 HTTP Client Examples

### Java Spring Boot RestTemplate
```java
@Service
public class InventoryServiceClient {
    
    private final RestTemplate restTemplate;
    private final String inventoryServiceUrl;
    
    public InventoryCheckResponse checkAvailability(Long productId, Integer quantity) {
        String url = inventoryServiceUrl + "/inventory/check-availability";
        
        InventoryCheckRequest request = new InventoryCheckRequest(productId, quantity);
        
        return restTemplate.postForObject(url, request, InventoryCheckResponse.class);
    }
    
    public InventoryUpdateResponse reserveStock(Long productId, Integer quantity) {
        String url = inventoryServiceUrl + "/inventory/reserve-stock";
        
        InventoryUpdateRequest request = new InventoryUpdateRequest(productId, quantity);
        
        return restTemplate.postForObject(url, request, InventoryUpdateResponse.class);
    }
}
```

### Java Spring Boot WebClient
```java
@Service
public class InventoryServiceClient {
    
    private final WebClient webClient;
    
    public Mono<InventoryCheckResponse> checkAvailability(Long productId, Integer quantity) {
        return webClient.post()
            .uri("/inventory/check-availability")
            .bodyValue(new InventoryCheckRequest(productId, quantity))
            .retrieve()
            .bodyToMono(InventoryCheckResponse.class);
    }
    
    public Mono<InventoryUpdateResponse> reserveStock(Long productId, Integer quantity) {
        return webClient.post()
            .uri("/inventory/reserve-stock")
            .bodyValue(new InventoryUpdateRequest(productId, quantity))
            .retrieve()
            .bodyToMono(InventoryUpdateResponse.class);
    }
}
```

## 🚨 Error Handling

### HTTP Status Codes
- **200 OK**: Request processed successfully
- **400 Bad Request**: Invalid request data (validation errors)
- **404 Not Found**: Product not found
- **500 Internal Server Error**: Unexpected server error

### Retry Logic
```java
@Retryable(value = {ConnectException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
public InventoryCheckResponse checkAvailabilityWithRetry(Long productId, Integer quantity) {
    return checkAvailability(productId, quantity);
}
```

## 🔒 Security Considerations

1. **Authentication**: Use service-to-service authentication tokens
2. **Rate Limiting**: Implement rate limiting for external services
3. **Logging**: All service-to-service calls are logged for audit purposes
4. **Validation**: Input validation is performed on all requests

## 📊 Monitoring

The Inventory Service logs all service-to-service communication:
- Availability checks
- Stock reservations
- Errors and failures
- Performance metrics

Example log entries:
```
2024-01-21 08:00:00 INFO  [inventory-service] Checking inventory availability for product ID: 1001, quantity: 10
2024-01-21 08:00:01 INFO  [inventory-service] Inventory available for product ID: 1001. Required: 10, Available: 68
2024-01-21 08:00:02 INFO  [inventory-service] Reserving stock for product ID: 1001, quantity: 10
2024-01-21 08:00:03 INFO  [inventory-service] Successfully updated inventory for product ID: 1001. Remaining quantity: 58
```

## 🎯 Best Practices

1. **Always check availability before reserving stock**
2. **Implement proper error handling and retries**
3. **Use appropriate timeouts for service calls**
4. **Monitor service health and performance**
5. **Implement circuit breakers for resilience**
6. **Log all service interactions for debugging**

---

This communication pattern ensures reliable inventory management across microservices while maintaining data consistency and providing clear feedback to calling services.
