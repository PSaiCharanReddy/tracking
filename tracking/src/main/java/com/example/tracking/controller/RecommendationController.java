package com.example.tracking.controller;

import com.example.tracking.entity.TransferRecommendation;
import com.example.tracking.service.TransferRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final TransferRecommendationService recommendationService;

    @PostMapping("/generate")
    public ResponseEntity<List<TransferRecommendation>> generateRecommendations() {
        List<TransferRecommendation> recommendations = recommendationService.generateRecommendations();
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TransferRecommendation>> getPendingRecommendations() {
        return ResponseEntity.ok(recommendationService.getPendingRecommendations());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<TransferRecommendation> approveRecommendation(@PathVariable Long id) {
        TransferRecommendation approved = recommendationService.approveRecommendation(id);
        return ResponseEntity.ok(approved);
    }

    @PutMapping("/{id}/execute")
    public ResponseEntity<TransferRecommendation> executeTransfer(@PathVariable Long id) {
        TransferRecommendation executed = recommendationService.executeTransfer(id);
        return ResponseEntity.ok(executed);
    }
}
