# Quick Start Guide - Inventory Service

Get the Inventory Service up and running in 5 minutes!

## Prerequisites
- Java 17 or higher installed
- Maven 3.6+ installed

## Step 1: Build the Project

```bash
cd inventory
mvn clean install
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX s
```

## Step 2: Run the Application

```bash
mvn spring-boot:run
```

Expected output:
```
Started InventoryApplication in X.XXX seconds
```

## Step 3: Verify the Service is Running

Open your browser and navigate to:
- **Health Check**: http://localhost:8081/inventory/health
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **H2 Console**: http://localhost:8081/h2-console

## Step 4: Test the API

### Option A: Using Browser (GET requests only)

Visit: http://localhost:8081/inventory/1001

You should see JSON response with inventory batches.

### Option B: Using cURL

```bash
# Get inventory for product 1001
curl http://localhost:8081/inventory/1001

# Update inventory (place order)
curl -X POST http://localhost:8081/inventory/update \
  -H "Content-Type: application/json" \
  -d '{"productId": 1001, "quantity": 10}'
```

### Option C: Using Swagger UI

1. Go to http://localhost:8081/swagger-ui.html
2. Expand any endpoint
3. Click "Try it out"
4. Enter parameters
5. Click "Execute"

## Step 5: Explore the Database

1. Open H2 Console: http://localhost:8081/h2-console
2. Use these credentials:
   - **JDBC URL**: `jdbc:h2:mem:inventorydb`
   - **Username**: `sa`
   - **Password**: (leave empty)
3. Click "Connect"
4. Run queries:
   ```sql
   SELECT * FROM products;
   SELECT * FROM inventory_batches;
   ```

## Step 6: Run Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=InventoryServiceTest
```

## Common Commands

```bash
# Clean and build
mvn clean package

# Run without tests
mvn spring-boot:run -DskipTests

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Generate test coverage report
mvn test jacoco:report
```

## Sample Test Workflow

### Test FIFO Inventory Deduction

1. **Check initial inventory for Smartwatch (Product 1005)**
   ```bash
   curl http://localhost:8081/inventory/product/1005
   ```
   Note the total quantity and batch details.

2. **Place an order for 50 units**
   ```bash
   curl -X POST http://localhost:8081/inventory/update \
     -H "Content-Type: application/json" \
     -d '{"productId": 1005, "quantity": 50}'
   ```

3. **Verify inventory was deducted from earliest expiry batches**
   ```bash
   curl http://localhost:8081/inventory/product/1005
   ```
   Compare with initial state - earliest expiry batches should be depleted first.

## Troubleshooting

### Port 8081 already in use
```bash
# Kill process on port 8081 (Windows)
netstat -ano | findstr :8081
taskkill /PID <PID> /F

# Or change port in application.yml
server:
  port: 8082
```

### Application won't start
```bash
# Check Java version
java -version

# Ensure Maven is installed
mvn -version

# Clean and rebuild
mvn clean install -U
```

### Tests failing
```bash
# Run with verbose output
mvn test -X

# Skip tests temporarily
mvn clean install -DskipTests
```

## Next Steps

- Review the [README.md](README.md) for detailed documentation
- Check [API_EXAMPLES.md](API_EXAMPLES.md) for more API examples
- Explore the code structure in `src/main/java`
- Modify CSV data in `src/main/resources/db/changelog/data/`

## Key Endpoints Summary

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/inventory/{productId}` | GET | Get batches sorted by expiry |
| `/inventory/product/{productId}` | GET | Get complete product inventory |
| `/inventory/all` | GET | Get all product inventories |
| `/inventory/update` | POST | Update inventory after order |
| `/inventory/health` | GET | Health check |

## Default Data

The service comes pre-loaded with:
- **5 Products**: Laptop, Smartphone, Tablet, Headphones, Smartwatch
- **10 Inventory Batches**: Various quantities and expiry dates

Product IDs: 1001, 1002, 1003, 1004, 1005

## Architecture Highlights

- **Factory Pattern**: Extensible inventory handling strategies
- **FIFO Strategy**: Automatic deduction from earliest expiry batches
- **H2 Database**: In-memory database with Liquibase migrations
- **Comprehensive Testing**: Unit tests with Mockito + Integration tests
- **API Documentation**: Auto-generated Swagger/OpenAPI docs

## Development Tips

1. **Hot Reload**: Use Spring DevTools for automatic restart on code changes
2. **Debug Mode**: Run with `-Ddebug` flag for detailed logs
3. **Custom Data**: Modify CSV files in `src/main/resources/db/changelog/data/`
4. **Add New Handler**: Implement `InventoryHandler` interface and annotate with `@Component`

## Support

For issues or questions:
1. Check the [README.md](README.md) troubleshooting section
2. Review test cases for usage examples
3. Check application logs for error details

---

**Happy Coding! 🚀**
