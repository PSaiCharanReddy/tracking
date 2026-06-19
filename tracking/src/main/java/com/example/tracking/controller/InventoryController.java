package com.example.tracking.controller;

import com.example.tracking.entity.Inventory;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.ProductRepository;
import com.example.tracking.repository.StoreRepository;
import com.example.tracking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<Inventory>> getInventoryByStore(@PathVariable Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        return ResponseEntity.ok(inventoryService.getInventoryByStore(store));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Inventory>> getInventoryByProduct(@PathVariable Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(inventoryService.getInventoryByProduct(product));
    }

    @PostMapping
    public ResponseEntity<Inventory> addInventory(@RequestBody Inventory inventory) {
        Inventory saved = inventoryService.addInventory(inventory);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/quantity")
    public ResponseEntity<Inventory> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        Inventory updated = inventoryService.updateInventoryQuantity(id, quantity);
        return ResponseEntity.ok(updated);
    }
}
