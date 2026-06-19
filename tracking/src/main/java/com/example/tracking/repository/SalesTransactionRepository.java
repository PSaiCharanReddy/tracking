package com.example.tracking.repository;

import com.example.tracking.entity.Product;
import com.example.tracking.entity.SalesTransaction;
import com.example.tracking.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SalesTransactionRepository extends JpaRepository<SalesTransaction, Long> {

    List<SalesTransaction> findByStore(Store store);

    List<SalesTransaction> findByProduct(Product product);

    List<SalesTransaction> findByStoreAndProduct(Store store, Product product);

    @Query("SELECT s FROM SalesTransaction s WHERE s.store = :store AND s.product = :product AND s.soldAt >= :startDate")
    List<SalesTransaction> findRecentSales(Store store, Product product, LocalDateTime startDate);

    @Query("SELECT s FROM SalesTransaction s WHERE s.soldAt >= :startDate")
    List<SalesTransaction> findSalesSince(LocalDateTime startDate);
}
