package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.ComparisonResultDto;
import com.exia.hcd.cq.service.CqComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cq")
@RequiredArgsConstructor
public class CqComparisonController {

    private final CqComparisonService cqComparisonService;

    @PostMapping("/compare/{uid}")
    public ResponseEntity<ComparisonResultDto> compare(
            @PathVariable String uid,
            @RequestParam String operationProd) {
        return ResponseEntity.ok(
                cqComparisonService.compare(uid, operationProd));
    }
}