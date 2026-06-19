package com.example.tracking.service;

import com.example.tracking.dto.SalesVelocity;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.SalesTransaction;
import com.example.tracking.entity.Store;
import com.example.tracking.repository.InventoryRepository;
import com.example.tracking.repository.SalesTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final SalesTransactionRepository salesTransactionRepository;
    private final InventoryRepository inventoryRepository;

    public SalesVelocity calculateSalesVelocity(Store store, Product product, int lookbackDays) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(lookbackDays);
        List<SalesTransaction> recentSales = salesTransactionRepository.findRecentSales(store, product, startDate);

        SalesVelocity velocity = new SalesVelocity();
        velocity.setStoreId(store.getId());
        velocity.setStoreName(store.getName());
        velocity.setProductId(product.getId());
        velocity.setProductName(product.getName());

        if (recentSales.isEmpty()) {
            velocity.setAverageDailySales(0.0);
            velocity.setStandardDeviation(0.0);
            velocity.setCurrentVelocity(0.0);
            velocity.setVelocityTrend("NO_DATA");
            velocity.setDaysOfStock(999);
            return velocity;
        }

        double totalSales = recentSales.stream()
                .mapToInt(SalesTransaction::getQuantitySold)
                .sum();
        double averageDailySales = totalSales / lookbackDays;
        velocity.setAverageDailySales(averageDailySales);

        double variance = recentSales.stream()
                .mapToDouble(sale -> {
                    long daysSinceStart = ChronoUnit.DAYS.between(startDate, sale.getSoldAt());
                    double dailyTotal = recentSales.stream()
                            .filter(s -> ChronoUnit.DAYS.between(startDate, s.getSoldAt()) == daysSinceStart)
                            .mapToInt(SalesTransaction::getQuantitySold)
                            .sum();
                    return Math.pow(dailyTotal - averageDailySales, 2);
                })
                .average()
                .orElse(0.0);
        double stdDev = Math.sqrt(variance);
        velocity.setStandardDeviation(stdDev);

        LocalDateTime last3Days = LocalDateTime.now().minusDays(3);
        double recentSalesTotal = recentSales.stream()
                .filter(s -> s.getSoldAt().isAfter(last3Days))
                .mapToInt(SalesTransaction::getQuantitySold)
                .sum();
        double currentVelocity = recentSalesTotal / 3.0;
        velocity.setCurrentVelocity(currentVelocity);

        if (currentVelocity > averageDailySales + stdDev) {
            velocity.setVelocityTrend("ACCELERATING");
        } else if (currentVelocity < averageDailySales - stdDev) {
            velocity.setVelocityTrend("DECELERATING");
        } else {
            velocity.setVelocityTrend("STABLE");
        }

        int currentStock = inventoryRepository.findByStoreAndProduct(store, product).stream()
                .mapToInt(inv -> inv.getQuantity())
                .sum();

        int daysOfStock = currentVelocity > 0 ? (int) Math.ceil(currentStock / currentVelocity) : 999;
        velocity.setDaysOfStock(daysOfStock);

        return velocity;
    }

    public double calculateDemandScore(Store store, Product product) {
        SalesVelocity velocity = calculateSalesVelocity(store, product, 7);

        double baseScore = velocity.getAverageDailySales();

        if ("ACCELERATING".equals(velocity.getVelocityTrend())) {
            baseScore *= 1.5;
        } else if ("DECELERATING".equals(velocity.getVelocityTrend())) {
            baseScore *= 0.7;
        }

        return baseScore;
    }

    public List<SalesVelocity> getAllStoreVelocities(Product product, int lookbackDays) {
        return inventoryRepository.findByProduct(product).stream()
                .map(inv -> calculateSalesVelocity(inv.getStore(), product, lookbackDays))
                .collect(Collectors.toList());
    }
}
