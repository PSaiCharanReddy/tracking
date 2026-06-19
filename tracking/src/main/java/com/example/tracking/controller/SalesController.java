package com.example.tracking.controller;

import com.example.tracking.entity.Product;
import com.example.tracking.entity.SalesTransaction;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.ProductRepository;
import com.example.tracking.repository.StoreRepository;
import com.example.tracking.service.SalesService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesService salesService;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    @PostMapping
    public ResponseEntity<SalesTransaction> recordSale(@RequestBody SaleRequest request) {
        Store store = storeRepository.findById(request.getStoreId())
                .orElseThrow(() -> new RuntimeException("Store not found"));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        SalesTransaction transaction = salesService.recordSale(store, product, request.getQuantity());
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<SalesTransaction>> getSalesByStore(@PathVariable Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        return ResponseEntity.ok(salesService.getSalesByStore(store));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<SalesTransaction>> getSalesByProduct(@PathVariable Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(salesService.getSalesByProduct(product));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<SalesTransaction>> getRecentSales(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(salesService.getRecentSales(days));
    }

    @Data
    public static class SaleRequest {
        private Long storeId;
        private Long productId;
        private Integer quantity;
    }
}
