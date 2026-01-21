package com.inventory.inventory.service.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Factory Pattern Implementation for Inventory Handlers
 * 
 * This factory demonstrates the power of the Factory Design Pattern for extensible
 * inventory management strategies. New handlers can be added without modifying
 * existing code - just implement the InventoryHandler interface and register as a Spring component.
 * 
 * Available Strategies:
 * - "fifoInventoryHandler": First In First Out (based on expiry date)
 * - "lifoInventoryHandler": Last In First Out (reverse expiry order)
 * 
 * Adding New Strategies:
 * 1. Implement InventoryHandler interface
 * 2. Annotate with @Component("yourHandlerName")
 * 3. Factory automatically registers the new handler
 * 4. Use via: factory.getHandler("yourHandlerName")
 * 
 * Benefits:
 * - Extensible: Add new strategies without code changes
 * - Maintainable: Each strategy is isolated
 * - Testable: Each strategy can be tested independently
 * - Configurable: Strategy can be switched at runtime
 */
@Component
@Slf4j
public class InventoryHandlerFactory {
    
    private final Map<String, InventoryHandler> handlers;
    
    public InventoryHandlerFactory(Map<String, InventoryHandler> handlers) {
        this.handlers = handlers;
        log.info("InventoryHandlerFactory initialized with {} handlers: {}", 
                handlers.size(), handlers.keySet());
        log.info("Available inventory strategies: {}", handlers.keySet());
    }
    
    public InventoryHandler getHandler(String handlerType) {
        log.debug("Retrieving inventory handler for type: {}", handlerType);
        
        InventoryHandler handler = handlers.get(handlerType);
        if (handler == null) {
            log.warn("Handler type '{}' not found. Using default 'fifoInventoryHandler'", handlerType);
            handler = handlers.get("fifoInventoryHandler");
        }
        
        if (handler == null) {
            throw new IllegalStateException("Default FIFO handler not found in factory");
        }
        
        log.debug("Using handler: {}", handler.getClass().getSimpleName());
        return handler;
    }
    
    public Map<String, InventoryHandler> getAllHandlers() {
        return handlers;
    }
}
