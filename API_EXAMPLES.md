# API Examples and Sample Requests

This document provides sample API requests and responses for testing the Inventory Service.

## Base URL
```
http://localhost:8081
```

## 1. Get Inventory Batches by Product ID

**Endpoint:** `GET /inventory/{productId}`

**Description:** Returns product inventory with batches sorted by expiry date for a given product.

### Request
```bash
curl -X GET http://localhost:8081/inventory/1001
```

### Response (200 OK)
```json
{
  "productId": 1001,
  "productName": "Laptop",
  "batches": [
    {
      "batchId": 1,
      "quantity": 68,
      "expiryDate": "2026-06-25"
    },
    {
      "batchId": 2,
      "quantity": 30,
      "expiryDate": "2026-08-15"
    }
  ]
}
```

---

## 2. Update Inventory After Order

**Endpoint:** `POST /inventory/update`

**Description:** Updates inventory after an order is placed using FIFO strategy.

### Request
```bash
curl -X POST http://localhost:8081/inventory/update \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1001,
    "quantity": 10
  }'
```

### Response (200 OK)
```json
{
  "success": true,
  "message": "Inventory updated successfully for product ID: 1001",
  "remainingQuantity": 58
}
```

---

## 3. Check Inventory Availability (Service-to-Service)

**Endpoint:** `POST /inventory/check-availability`

**Description:** Check if sufficient inventory is available for a product. Used by other services to communicate with Inventory Service.

### Request
```bash
curl -X POST http://localhost:8081/inventory/check-availability \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1001,
    "quantity": 10
  }'
```

### Response (200 OK) - Available
```json
{
  "available": true,
  "message": "Inventory available for product ID: 1001",
  "availableQuantity": 68,
  "requestedQuantity": 10,
  "productId": 1001
}
```

### Response (200 OK) - Not Available
```json
{
  "available": false,
  "message": "Insufficient inventory for product ID: 1001. Required: 100, Available: 68",
  "availableQuantity": 68,
  "requestedQuantity": 100,
  "productId": 1001
}
```

## Error Scenarios

### Product Not Found (404)

#### Request
```bash
curl -X GET http://localhost:8081/inventory/9999
```

#### Response (404 NOT FOUND)
```json
{
  "message": "Product not found with ID: 9999"
}
```

---

### Insufficient Inventory (400)

#### Request
```bash
curl -X POST http://localhost:8081/inventory/update \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1001,
    "quantity": 1000
  }'
```

#### Response (400 BAD REQUEST)
```json
{
  "message": "Insufficient inventory for product ID: 1001. Required: 1000, Available: 68"
}
```

---

## Testing with Postman

### Import Collection

1. Open Postman
2. Create a new collection: "Inventory Service"
3. Add the following requests:

#### Get Inventory Batches
- Method: GET
- URL: `http://localhost:8081/inventory/{{productId}}`
- Variable: `productId = 1001`

#### Update Inventory
- Method: POST
- URL: `http://localhost:8081/inventory/update`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "productId": 1001,
  "quantity": 10
}
```

#### Check Inventory Availability
- Method: POST
- URL: `http://localhost:8081/inventory/check-availability`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "productId": 1001,
  "quantity": 10
}
```

#### Atomic Check and Reserve
- Method: POST
- URL: `http://localhost:8081/inventory/check-and-reserve`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "productId": 1001,
  "quantity": 10
}
```

---

## Testing Sequence

### Complete FIFO Test Flow

1. **Check initial inventory for Smartwatch (Product 1005)**
```bash
curl -X GET http://localhost:8081/inventory/1005
```
Expected: List of batches sorted by expiry date

2. **Place order for 50 units**
```bash
curl -X POST http://localhost:8081/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"productId": 1005, "quantity": 50}'
```
Expected: Success, remaining quantity shown in response

3. **Verify updated inventory**
```bash
curl -X GET http://localhost:8081/inventory/1005
```
Expected: Batches with earliest expiry dates depleted first

4. **Place another order for 30 units**
```bash
curl -X POST http://localhost:8081/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"productId": 1005, "quantity": 30}'
```
Expected: Success, remaining quantity updated

5. **Final verification**
```bash
curl -X GET http://localhost:8081/inventory/1005
```
Expected: Further depletion of batches following FIFO order

---

### Service-to-Service Communication Test Flow

1. **Check availability before order**
```bash
curl -X POST http://localhost:8081/inventory/check-availability \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'
```
Expected: Available response with available quantity

2. **Use atomic check and reserve (recommended)**
```bash
curl -X POST http://localhost:8081/inventory/check-and-reserve \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'
```
Expected: Success with remaining quantity

3. **Verify inventory after reservation**
```bash
curl -X GET http://localhost:8081/inventory/1001
```
Expected: Updated batches with reduced quantities

4. **Test insufficient inventory scenario**
```bash
curl -X POST http://localhost:8081/inventory/check-and-reserve \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 1000}'
```
Expected: 400 Bad Request with insufficient inventory message

---

## Race Condition Prevention Test

### Concurrent Request Simulation

Open multiple terminal windows and run these commands simultaneously:

```bash
# Terminal 1
curl -X POST http://localhost:8081/inventory/check-and-reserve \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 30}'

# Terminal 2 (run immediately after)
curl -X POST http://localhost:8081/inventory/check-and-reserve \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 30}'

# Terminal 3 (run immediately after)
curl -X POST http://localhost:8081/inventory/check-and-reserve \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 30}'
```

**Expected Result:** Only the requests that can be fully satisfied will succeed. Others will fail immediately with insufficient inventory error.

---

## H2 Database Queries

Access H2 Console: http://localhost:8081/h2-console

### View All Products
```sql
SELECT * FROM products;
```

### View All Inventory Batches
```sql
SELECT * FROM inventory_batches ORDER BY expiry_date;
```

### View Inventory for Specific Product
```sql
SELECT ib.*, p.product_name 
FROM inventory_batches ib
JOIN products p ON ib.product_id = p.product_id
WHERE ib.product_id = 1005
ORDER BY ib.expiry_date;
```

### Total Inventory by Product
```sql
SELECT p.product_id, p.product_name, SUM(ib.quantity) as total_quantity
FROM products p
LEFT JOIN inventory_batches ib ON p.product_id = ib.product_id
GROUP BY p.product_id, p.product_name;
```
