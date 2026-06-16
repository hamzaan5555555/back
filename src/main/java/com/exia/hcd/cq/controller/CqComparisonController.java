package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.ComparisonResultDto;
import com.exia.hcd.cq.entity.QualityControl;
import com.exia.hcd.cq.service.CqComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cq")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // ضرورية باش React ميعطيكش إيرور دياال CORS
public class CqComparisonController {

    private final CqComparisonService cqComparisonService;

    // 1. ديكلنشاج المقارنة (من Postman أو React أو الباكاند دياال الموديراسيون)
    @PostMapping("/compare/{uid}")
    public ResponseEntity<ComparisonResultDto> compare(@PathVariable String uid) {
        // ✅ حيدنا operationProd من هنا
        return ResponseEntity.ok(cqComparisonService.compare(uid));
    }

    // 2. ليستة ديال الروپورات للـ Écran 1 (Tableau)
    @GetMapping("/comparisons")
    public ResponseEntity<List<QualityControl>> getAllComparisons(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(
                cqComparisonService.getAllReportsFiltered(date, status));
    }

    @GetMapping("/comparisons/export")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status) {
        byte[] csv = cqComparisonService.exportToCsv(date, status);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=qc-rapport.csv")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .body(csv);
    }

    @GetMapping("/comparisons/{uid}/image")
    public ResponseEntity<String> getImage(@PathVariable String uid) {
        String base64 = cqComparisonService.getImageByUid(uid);
        return ResponseEntity.ok(base64);
    }

    // 3. تفاصيل روپور واحد للـ Écran 2
    @GetMapping("/comparisons/{uid}")
    public ResponseEntity<QualityControl> getComparisonByUid(@PathVariable String uid) {
        return cqComparisonService.getReportByUid(uid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}