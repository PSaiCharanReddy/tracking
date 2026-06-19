package com.example.tracking.service;

import com.example.tracking.entity.Product;
import com.example.tracking.entity.SalesTransaction;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.SalesTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final SalesTransactionRepository salesTransactionRepository;

    @Transactional
    public SalesTransaction recordSale(Store store, Product product, Integer quantity) {
        SalesTransaction transaction = new SalesTransaction();
        transaction.setStore(store);
        transaction.setProduct(product);
        transaction.setQuantitySold(quantity);
        transaction.setSoldAt(LocalDateTime.now());
        return salesTransactionRepository.save(transaction);
    }

    public List<SalesTransaction> getSalesByStore(Store store) {
        return salesTransactionRepository.findByStore(store);
    }

    public List<SalesTransaction> getSalesByProduct(Product product) {
        return salesTransactionRepository.findByProduct(product);
    }

    public List<SalesTransaction> getRecentSales(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        return salesTransactionRepository.findSalesSince(startDate);
    }
}
