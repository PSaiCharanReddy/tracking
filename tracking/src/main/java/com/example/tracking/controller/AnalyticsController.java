package com.example.tracking.controller;

import com.example.tracking.dto.SalesVelocity;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.ProductRepository;
import com.example.tracking.repository.StoreRepository;
import com.example.tracking.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final StatisticsService statisticsService;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    @GetMapping("/velocity/store/{storeId}/product/{productId}")
    public ResponseEntity<SalesVelocity> getSalesVelocity(
            @PathVariable Long storeId,
            @PathVariable Long productId,
            @RequestParam(defaultValue = "7") int lookbackDays) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        SalesVelocity velocity = statisticsService.calculateSalesVelocity(store, product, lookbackDays);
        return ResponseEntity.ok(velocity);
    }

    @GetMapping("/velocity/product/{productId}")
    public ResponseEntity<List<SalesVelocity>> getAllStoreVelocities(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "7") int lookbackDays) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        List<SalesVelocity> velocities = statisticsService.getAllStoreVelocities(product, lookbackDays);
        return ResponseEntity.ok(velocities);
    }

    @GetMapping("/demand/store/{storeId}/product/{productId}")
    public ResponseEntity<Double> getDemandScore(
            @PathVariable Long storeId,
            @PathVariable Long productId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        double demandScore = statisticsService.calculateDemandScore(store, product);
        return ResponseEntity.ok(demandScore);
    }
}
