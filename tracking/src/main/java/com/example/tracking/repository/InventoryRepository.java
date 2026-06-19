package com.example.tracking.repository;

import com.example.tracking.entity.Inventory;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByStore(Store store);

    List<Inventory> findByProduct(Product product);

    List<Inventory> findByStoreAndProduct(Store store, Product product);

    @Query("SELECT i FROM Inventory i WHERE i.expiresAt <= :expiryThreshold AND i.quantity > 0")
    List<Inventory> findExpiringInventory(LocalDateTime expiryThreshold);

    @Query("SELECT i FROM Inventory i WHERE i.quantity > 0 ORDER BY i.expiresAt ASC")
    List<Inventory> findAllActiveInventory();
}
