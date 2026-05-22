package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.SampleResultDto;
import com.exia.hcd.cq.service.CqMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/mapping")
@RequiredArgsConstructor
public class MappingController {

    private final CqMappingService cqMappingService;

    @PostMapping("/migrate/all")
    public ResponseEntity<String> migrateAll() {
        cqMappingService.migrateAll();
        return ResponseEntity.ok("Migration terminée ✅");
    }

    @PostMapping("/migrate/{uid}")
    public ResponseEntity<String> migrateOne(@PathVariable String uid) {
        return ResponseEntity.ok(cqMappingService.migrateOne(uid));
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> getCount() {
        return ResponseEntity.ok(cqMappingService.getMigratedCount());
    }

    @PostMapping("/sample/{date}")
    public ResponseEntity<SampleResultDto> selectSample(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(cqMappingService.selectSample(date));
    }
}