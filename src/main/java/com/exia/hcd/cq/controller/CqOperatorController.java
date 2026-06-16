package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.OperatorRankingDto;
import com.exia.hcd.cq.service.CqOperatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cq/operators")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CqOperatorController {

    private final CqOperatorService cqOperatorService;

    @GetMapping("/ranking")
    public ResponseEntity<List<OperatorRankingDto>> getRanking(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(
                cqOperatorService.getOperatorRanking(dateFrom, dateTo));
    }

    @GetMapping("/ai-accuracy")
    public ResponseEntity<Map<String, Object>> getAiAccuracy(
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        return ResponseEntity.ok(
                cqOperatorService.getAiAccuracy(dateFrom, dateTo));
    }
}