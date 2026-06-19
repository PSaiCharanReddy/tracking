package com.example.tracking.service;

import com.example.tracking.dto.ExpirationAlert;
import com.example.tracking.entity.Inventory;
import com.example.tracking.entity.Product;
import com.example.tracking.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final InventoryRepository inventoryRepository;

    public List<ExpirationAlert> getExpirationAlerts() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusHours(48);

        List<Inventory> expiringInventory = inventoryRepository.findExpiringInventory(threshold);

        return expiringInventory.stream()
                .map(inv -> {
                    ExpirationAlert alert = new ExpirationAlert();
                    alert.setInventoryId(inv.getId());
                    alert.setProductId(inv.getProduct().getId());
                    alert.setProductName(inv.getProduct().getName());
                    alert.setStoreId(inv.getStore().getId());
                    alert.setStoreName(inv.getStore().getName());
                    alert.setQuantity(inv.getQuantity());
                    alert.setExpiresAt(inv.getExpiresAt());

                    long hoursUntilExpiry = ChronoUnit.HOURS.between(now, inv.getExpiresAt());
                    alert.setHoursUntilExpiry(hoursUntilExpiry);

                    if (hoursUntilExpiry <= 12) {
                        alert.setSeverity("CRITICAL");
                        alert.setRecommendedAction("IMMEDIATE_DISCOUNT_OR_DONATION");
                    } else if (hoursUntilExpiry <= 24) {
                        alert.setSeverity("HIGH");
                        alert.setRecommendedAction("TRANSFER_OR_DISCOUNT");
                    } else {
                        alert.setSeverity("MEDIUM");
                        alert.setRecommendedAction("CONSIDER_TRANSFER");
                    }

                    return alert;
                })
                .collect(Collectors.toList());
    }

    public List<ExpirationAlert> getAlertsByStore(Long storeId) {
        return getExpirationAlerts().stream()
                .filter(alert -> alert.getStoreId().equals(storeId))
                .collect(Collectors.toList());
    }

    public List<ExpirationAlert> getAlertsBySeverity(String severity) {
        return getExpirationAlerts().stream()
                .filter(alert -> alert.getSeverity().equals(severity))
                .collect(Collectors.toList());
    }
}
