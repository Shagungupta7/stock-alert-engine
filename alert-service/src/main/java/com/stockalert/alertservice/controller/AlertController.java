package com.stockalert.alertservice.controller;

import com.stockalert.alertservice.dto.AlertDto;
import com.stockalert.alertservice.security.AuthenticatedUser;
import com.stockalert.alertservice.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @PostMapping
    public ResponseEntity<AlertDto.AlertResponse> createAlert(
            @Valid @RequestBody AlertDto.CreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alertService.createAlert(request, user));
    }

    @GetMapping
    public ResponseEntity<List<AlertDto.AlertResponse>> getUserAlerts(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(alertService.getUserAlerts(user.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertDto.AlertResponse> getAlert(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(alertService.getAlert(id, user.getUserId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancelAlert(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        alertService.cancelAlert(id, user.getUserId());
        return ResponseEntity.ok(Map.of("message", "Alert cancelled successfully"));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "alert-service"));
    }
}
