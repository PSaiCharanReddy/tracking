package com.example.tracking.service;

import com.example.tracking.dto.SalesVelocity;
import com.example.tracking.entity.Inventory;
import com.example.tracking.entity.Product;
import com.example.tracking.entity.Store;
import com.example.tracking.entity.TransferRecommendation;
import com.example.tracking.repository.InventoryRepository;
import com.example.tracking.repository.ProductRepository;
import com.example.tracking.repository.StoreRepository;
import com.example.tracking.repository.TransferRecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransferRecommendationService {

    private final InventoryRepository inventoryRepository;
    private final StatisticsService statisticsService;
    private final TransferRecommendationRepository transferRecommendationRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    @Transactional
    public List<TransferRecommendation> generateRecommendations() {
        List<TransferRecommendation> recommendations = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        List<Product> allProducts = productRepository.findAll();

        for (Product product : allProducts) {
            List<Inventory> productInventories = inventoryRepository.findByProduct(product);

            if (productInventories.isEmpty()) {
                continue;
            }

            Map<Store, List<Inventory>> inventoryByStore = productInventories.stream()
                    .filter(inv -> inv.getQuantity() > 0)
                    .collect(Collectors.groupingBy(Inventory::getStore));

            List<StoreVelocityData> storeData = new ArrayList<>();

            for (Map.Entry<Store, List<Inventory>> entry : inventoryByStore.entrySet()) {
                Store store = entry.getKey();
                List<Inventory> storeInventory = entry.getValue();

                int totalStock = storeInventory.stream()
                        .mapToInt(Inventory::getQuantity)
                        .sum();

                Inventory earliestExpiry = storeInventory.stream()
                        .min(Comparator.comparing(Inventory::getExpiresAt))
                        .orElse(null);

                if (earliestExpiry == null) {
                    continue;
                }

                long hoursToExpiry = ChronoUnit.HOURS.between(now, earliestExpiry.getExpiresAt());

                SalesVelocity velocity = statisticsService.calculateSalesVelocity(store, product, 7);

                StoreVelocityData data = new StoreVelocityData();
                data.store = store;
                data.inventory = storeInventory;
                data.totalStock = totalStock;
                data.velocity = velocity;
                data.hoursToExpiry = hoursToExpiry;
                data.demandScore = statisticsService.calculateDemandScore(store, product);

                storeData.add(data);
            }

            List<StoreVelocityData> lowVelocityStores = storeData.stream()
                    .filter(sd -> sd.velocity.getDaysOfStock() > (sd.hoursToExpiry / 24.0))
                    .sorted(Comparator.comparing(sd -> sd.hoursToExpiry))
                    .collect(Collectors.toList());

            List<StoreVelocityData> highVelocityStores = storeData.stream()
                    .filter(sd -> sd.velocity.getDaysOfStock() <= (sd.hoursToExpiry / 24.0) * 0.7)
                    .sorted(Comparator.comparing((StoreVelocityData sd) -> sd.demandScore).reversed())
                    .collect(Collectors.toList());

            for (StoreVelocityData lowVelStore : lowVelocityStores) {
                for (StoreVelocityData highVelStore : highVelocityStores) {
                    if (lowVelStore.store.getId().equals(highVelStore.store.getId())) {
                        continue;
                    }

                    int surplusQuantity = (int) (lowVelStore.totalStock -
                            (lowVelStore.velocity.getAverageDailySales() * (lowVelStore.hoursToExpiry / 24.0)));

                    if (surplusQuantity <= 0) {
                        continue;
                    }

                    int deficitQuantity = (int) ((highVelStore.velocity.getAverageDailySales() *
                            (highVelStore.hoursToExpiry / 24.0)) - highVelStore.totalStock);

                    if (deficitQuantity <= 0) {
                        continue;
                    }

                    int transferQuantity = Math.min(surplusQuantity, deficitQuantity);
                    transferQuantity = Math.min(transferQuantity, lowVelStore.totalStock);

                    if (transferQuantity <= 0) {
                        continue;
                    }

                    double urgencyScore = calculateUrgencyScore(lowVelStore, highVelStore, transferQuantity);

                    TransferRecommendation recommendation = new TransferRecommendation();
                    recommendation.setProduct(product);
                    recommendation.setFromStore(lowVelStore.store);
                    recommendation.setToStore(highVelStore.store);
                    recommendation.setRecommendedQuantity(transferQuantity);
                    recommendation.setUrgencyScore(urgencyScore);
                    recommendation.setReason(String.format(
                            "Source store has %d days of stock with %.1f avg daily sales. " +
                            "Target store has %.1f avg daily sales and high demand. " +
                            "Product expires in %d hours.",
                            lowVelStore.velocity.getDaysOfStock(),
                            lowVelStore.velocity.getAverageDailySales(),
                            highVelStore.velocity.getAverageDailySales(),
                            lowVelStore.hoursToExpiry
                    ));

                    recommendations.add(recommendation);
                }
            }
        }

        recommendations.sort(Comparator.comparing(TransferRecommendation::getUrgencyScore).reversed());

        for (TransferRecommendation recommendation : recommendations) {
            transferRecommendationRepository.save(recommendation);
        }

        return recommendations;
    }

    private double calculateUrgencyScore(StoreVelocityData lowVel, StoreVelocityData highVel, int transferQty) {
        double expiryFactor = 100.0 / Math.max(lowVel.hoursToExpiry, 1);

        double demandDifference = highVel.demandScore - lowVel.demandScore;

        double quantityFactor = transferQty / 10.0;

        double wasteRiskFactor = (lowVel.totalStock / Math.max(lowVel.velocity.getAverageDailySales(), 0.1)) * 10;

        return (expiryFactor * 0.4) + (demandDifference * 0.3) + (quantityFactor * 0.15) + (wasteRiskFactor * 0.15);
    }

    public List<TransferRecommendation> getPendingRecommendations() {
        return transferRecommendationRepository.findByStatusOrderByUrgencyScoreDesc(
                TransferRecommendation.RecommendationStatus.PENDING);
    }

    @Transactional
    public TransferRecommendation approveRecommendation(Long recommendationId) {
        TransferRecommendation recommendation = transferRecommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        recommendation.setStatus(TransferRecommendation.RecommendationStatus.APPROVED);
        return transferRecommendationRepository.save(recommendation);
    }

    @Transactional
    public TransferRecommendation executeTransfer(Long recommendationId) {
        TransferRecommendation recommendation = transferRecommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        List<Inventory> sourceInventory = inventoryRepository.findByStoreAndProduct(
                recommendation.getFromStore(), recommendation.getProduct());

        int remainingToTransfer = recommendation.getRecommendedQuantity();

        sourceInventory.sort(Comparator.comparing(Inventory::getExpiresAt));

        for (Inventory inv : sourceInventory) {
            if (remainingToTransfer <= 0) {
                break;
            }

            int transferFromThis = Math.min(inv.getQuantity(), remainingToTransfer);
            inv.setQuantity(inv.getQuantity() - transferFromThis);
            inv.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inv);

            Inventory targetInventory = new Inventory();
            targetInventory.setProduct(recommendation.getProduct());
            targetInventory.setStore(recommendation.getToStore());
            targetInventory.setQuantity(transferFromThis);
            targetInventory.setManufacturedAt(inv.getManufacturedAt());
            targetInventory.setExpiresAt(inv.getExpiresAt());
            targetInventory.setReceivedAt(LocalDateTime.now());
            targetInventory.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(targetInventory);

            remainingToTransfer -= transferFromThis;
        }

        recommendation.setStatus(TransferRecommendation.RecommendationStatus.EXECUTED);
        recommendation.setExecutedAt(LocalDateTime.now());
        return transferRecommendationRepository.save(recommendation);
    }

    private static class StoreVelocityData {
        Store store;
        List<Inventory> inventory;
        int totalStock;
        SalesVelocity velocity;
        long hoursToExpiry;
        double demandScore;
    }
}
