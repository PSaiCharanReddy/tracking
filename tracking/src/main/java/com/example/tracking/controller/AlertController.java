package com.example.tracking.controller;

import com.example.tracking.dto.ExpirationAlert;
import com.example.tracking.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<List<ExpirationAlert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getExpirationAlerts());
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<ExpirationAlert>> getAlertsByStore(@PathVariable Long storeId) {
        return ResponseEntity.ok(alertService.getAlertsByStore(storeId));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<ExpirationAlert>> getAlertsBySeverity(@PathVariable String severity) {
        return ResponseEntity.ok(alertService.getAlertsBySeverity(severity));
    }
}
