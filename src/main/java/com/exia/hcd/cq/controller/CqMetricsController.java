package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.DailyMetricsDto;
import com.exia.hcd.cq.dto.MonthlyMetricsDto;
import com.exia.hcd.cq.service.CqMetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/cq/metrics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CqMetricsController {

    private final CqMetricsService cqMetricsService;

    // ✅ Métriques journalières
    @GetMapping("/daily")
    public ResponseEntity<DailyMetricsDto> getDailyMetrics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(cqMetricsService.getDailyMetrics(date));
    }

    // ✅ Métriques mensuelles
    @GetMapping("/monthly")
    public ResponseEntity<MonthlyMetricsDto> getMonthlyMetrics(
            @RequestParam String month) {
        return ResponseEntity.ok(cqMetricsService.getMonthlyMetrics(month));
    }
}