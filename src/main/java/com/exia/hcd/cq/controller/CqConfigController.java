package com.exia.hcd.cq.controller;

import com.exia.hcd.cq.dto.HolidayDto;
import com.exia.hcd.cq.dto.SamplingConfigDto;
import com.exia.hcd.cq.service.CqConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CqConfigController {

    private final CqConfigService cqConfigService;

    // ===== SAMPLING =====
    @GetMapping("/sampling")
    public ResponseEntity<SamplingConfigDto> getSampling() {
        return ResponseEntity.ok(cqConfigService.getSamplingConfig());
    }

    @PutMapping("/sampling")
    public ResponseEntity<SamplingConfigDto> updateSampling(
            @RequestBody SamplingConfigDto dto) {
        return ResponseEntity.ok(cqConfigService.updateSamplingConfig(dto));
    }

    // ===== HOLIDAYS =====
    @GetMapping("/holidays")
    public ResponseEntity<List<HolidayDto>> getHolidays(
            @RequestParam(required = false) Integer year) {
        if (year != null) {
            return ResponseEntity.ok(cqConfigService.getHolidaysByYear(year));
        }
        return ResponseEntity.ok(cqConfigService.getAllHolidays());
    }

    @PostMapping("/holidays")
    public ResponseEntity<HolidayDto> addHoliday(@RequestBody HolidayDto dto) {
        return ResponseEntity.ok(cqConfigService.addHoliday(dto));
    }

    @PutMapping("/holidays/{id}")
    public ResponseEntity<HolidayDto> updateHoliday(
            @PathVariable Long id, @RequestBody HolidayDto dto) {
        return ResponseEntity.ok(cqConfigService.updateHoliday(id, dto));
    }

    @DeleteMapping("/holidays/{id}")
    public ResponseEntity<Void> deleteHoliday(@PathVariable Long id) {
        cqConfigService.deleteHoliday(id);
        return ResponseEntity.noContent().build();
    }
    // ===== SCHEDULE / J+1 =====
    @GetMapping("/schedule")
    public ResponseEntity<Map<String, Object>> getSchedule() {
        SamplingConfigDto config = cqConfigService.getSamplingConfig();

        Map<String, Object> schedule = new LinkedHashMap<>();
        schedule.put("jplus1Enabled", config.getJplus1Enabled());
        schedule.put("jplus1Days", config.getJplus1Days());
        schedule.put("weekendForwardEnabled", config.getWeekendForwardEnabled());
        schedule.put("businessDays", List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"));
        schedule.put("nextExecutionDate", calculateNextExecutionDate(
                config.getJplus1Enabled(),
                config.getJplus1Days(),
                config.getWeekendForwardEnabled()
        ));

        return ResponseEntity.ok(schedule);
    }

    @PutMapping("/schedule")
    public ResponseEntity<SamplingConfigDto> updateSchedule(
            @RequestBody Map<String, Object> body) {
        SamplingConfigDto config = cqConfigService.getSamplingConfig();

        if (body.containsKey("jplus1Enabled")) {
            config.setJplus1Enabled((Boolean) body.get("jplus1Enabled"));
        }
        if (body.containsKey("jplus1Days")) {
            config.setJplus1Days(((Number) body.get("jplus1Days")).intValue());
        }
        if (body.containsKey("weekendForwardEnabled")) {
            config.setWeekendForwardEnabled((Boolean) body.get("weekendForwardEnabled"));
        }

        return ResponseEntity.ok(cqConfigService.updateSamplingConfig(config));
    }

    private String calculateNextExecutionDate(
            Boolean jplus1Enabled, Integer jplus1Days, Boolean weekendForward) {

        LocalDate next = LocalDate.now();

        if (Boolean.TRUE.equals(jplus1Enabled)) {
            next = next.plusDays(jplus1Days != null ? jplus1Days : 1);
        }

        // Si weekend → pousser au lundi
        if (Boolean.TRUE.equals(weekendForward)) {
            if (next.getDayOfWeek().getValue() == 6) { // Samedi
                next = next.plusDays(2);
            } else if (next.getDayOfWeek().getValue() == 7) { // Dimanche
                next = next.plusDays(1);
            }
        }

        // Vérifier jours fériés
        while (cqConfigService.isHoliday(next)) {
            next = next.plusDays(1);
        }

        return next.toString();
    }
}