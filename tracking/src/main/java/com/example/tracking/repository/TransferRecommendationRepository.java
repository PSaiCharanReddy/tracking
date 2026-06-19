package com.example.tracking.repository;

import com.example.tracking.entity.TransferRecommendation;
import com.example.tracking.entity.TransferRecommendation.RecommendationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransferRecommendationRepository extends JpaRepository<TransferRecommendation, Long> {

    List<TransferRecommendation> findByStatus(RecommendationStatus status);

    List<TransferRecommendation> findByStatusOrderByUrgencyScoreDesc(RecommendationStatus status);
}
