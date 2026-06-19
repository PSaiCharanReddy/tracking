package com.example.tracking.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfer_recommendations")
@Data
public class TransferRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "from_store_id", nullable = false)
    private Store fromStore;

    @ManyToOne
    @JoinColumn(name = "to_store_id", nullable = false)
    private Store toStore;

    @Column(nullable = false)
    private Integer recommendedQuantity;

    @Column(nullable = false)
    private Double urgencyScore;

    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationStatus status = RecommendationStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime executedAt;

    public enum RecommendationStatus {
        PENDING, APPROVED, EXECUTED, REJECTED, EXPIRED
    }
}
