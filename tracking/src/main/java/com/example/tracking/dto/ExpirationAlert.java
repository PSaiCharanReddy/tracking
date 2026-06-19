package com.example.tracking.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExpirationAlert {
    private Long inventoryId;
    private Long productId;
    private String productName;
    private Long storeId;
    private String storeName;
    private Integer quantity;
    private LocalDateTime expiresAt;
    private Long hoursUntilExpiry;
    private String severity;
    private String recommendedAction;
}
