package com.example.tracking.service;

import com.example.tracking.entity.Inventory;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAllActiveInventory();
    }

    public List<Inventory> getInventoryByStore(Store store) {
        return inventoryRepository.findByStore(store);
    }

    public List<Inventory> getInventoryByProduct(Product product) {
        return inventoryRepository.findByProduct(product);
    }

    @Transactional
    public Inventory addInventory(Inventory inventory) {
        inventory.setReceivedAt(LocalDateTime.now());
        inventory.setUpdatedAt(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public Inventory updateInventoryQuantity(Long inventoryId, Integer newQuantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        inventory.setQuantity(newQuantity);
        inventory.setUpdatedAt(LocalDateTime.now());
        return inventoryRepository.save(inventory);
    }
}
