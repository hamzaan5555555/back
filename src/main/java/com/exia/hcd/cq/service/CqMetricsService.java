package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.*;
import com.exia.hcd.cq.entity.QualityControl;
import com.exia.hcd.cq.repository.QualityControlRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqMetricsService {

    private final QualityControlRepository qualityControlRepository;
    private final ObjectMapper objectMapper;

    // ==========================================
    // MÉTRIQUES JOURNALIÈRES
    // ==========================================
    public DailyMetricsDto getDailyMetrics(LocalDate date) {
        log.info("📊 Calcul métriques journalières pour: {}", date);

        // Récupérer tous les rapports du jour
        List<QualityControl> reports = qualityControlRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(r -> r.getSampleDate() != null &&
                        r.getSampleDate().equals(date))
                .toList();

        if (reports.isEmpty()) {
            return DailyMetricsDto.builder()
                    .date(date.toString())
                    .totalPa(0)
                    .totalPaOk(0)
                    .totalPaKo(0)
                    .tauxPaOk(0.0)
                    .fieldAccuracy(new LinkedHashMap<>())
                    .top5ChampErreur(new ArrayList<>())
                    .build();
        }

        // 1. Calcul PA OK/KO
        int totalPa = reports.size();
        int totalPaOk = (int) reports.stream()
                .filter(r -> "OK".equals(r.getStatusMatch()))
                .count();
        int totalPaKo = totalPa - totalPaOk;
        double tauxPaOk = totalPa > 0
                ? Math.round((double) totalPaOk / totalPa * 10000.0) / 100.0
                : 0.0;

        // 2. Calcul field accuracy
        Map<String, FieldAccuracyDto> fieldAccuracy = calculateFieldAccuracy(reports);

        // 3. Top 5 champs en erreur
        List<FieldAccuracyDto> top5 = fieldAccuracy.values().stream()
                .filter(f -> f.getTotalKo() > 0)
                .sorted(Comparator.comparingInt(FieldAccuracyDto::getTotalKo).reversed())
                .limit(5)
                .toList();

        log.info("✅ Métriques calculées — PA OK: {}/{}  Taux: {}%",
                totalPaOk, totalPa, tauxPaOk);

        return DailyMetricsDto.builder()
                .date(date.toString())
                .totalPa(totalPa)
                .totalPaOk(totalPaOk)
                .totalPaKo(totalPaKo)
                .tauxPaOk(tauxPaOk)
                .fieldAccuracy(fieldAccuracy)
                .top5ChampErreur(top5)
                .build();
    }

    // ==========================================
    // MÉTRIQUES MENSUELLES
    // ==========================================
    public MonthlyMetricsDto getMonthlyMetrics(String month) {
        log.info("📊 Calcul métriques mensuelles pour: {}", month);

        // Récupérer tous les rapports du mois
        List<QualityControl> reports = qualityControlRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(r -> r.getSampleDate() != null &&
                        r.getSampleDate().toString().startsWith(month))
                .toList();

        if (reports.isEmpty()) {
            return MonthlyMetricsDto.builder()
                    .month(month)
                    .totalPa(0)
                    .totalPaOk(0)
                    .totalPaKo(0)
                    .tauxPaOk(0.0)
                    .tendances(new ArrayList<>())
                    .top5ChampErreur(new ArrayList<>())
                    .build();
        }

        // 1. Totaux mensuels
        int totalPa = reports.size();
        int totalPaOk = (int) reports.stream()
                .filter(r -> "OK".equals(r.getStatusMatch()))
                .count();
        int totalPaKo = totalPa - totalPaOk;
        double tauxPaOk = totalPa > 0
                ? Math.round((double) totalPaOk / totalPa * 10000.0) / 100.0
                : 0.0;

        // 2. Tendances journalières
        Map<LocalDate, List<QualityControl>> byDay = reports.stream()
                .collect(Collectors.groupingBy(QualityControl::getSampleDate));

        List<DailyTrendDto> tendances = byDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    LocalDate day = entry.getKey();
                    List<QualityControl> dayReports = entry.getValue();
                    int dayTotal = dayReports.size();
                    int dayOk = (int) dayReports.stream()
                            .filter(r -> "OK".equals(r.getStatusMatch()))
                            .count();
                    double dayTaux = dayTotal > 0
                            ? Math.round((double) dayOk / dayTotal * 10000.0) / 100.0
                            : 0.0;
                    return DailyTrendDto.builder()
                            .date(day.toString())
                            .totalPa(dayTotal)
                            .totalPaOk(dayOk)
                            .tauxPaOk(dayTaux)
                            .build();
                })
                .toList();

        // 3. Field accuracy mensuelle
        Map<String, FieldAccuracyDto> fieldAccuracy = calculateFieldAccuracy(reports);

        // 4. Top 5 champs en erreur
        List<FieldAccuracyDto> top5 = fieldAccuracy.values().stream()
                .filter(f -> f.getTotalKo() > 0)
                .sorted(Comparator.comparingInt(FieldAccuracyDto::getTotalKo).reversed())
                .limit(5)
                .toList();

        log.info("✅ Métriques mensuelles — PA OK: {}/{} Taux: {}%",
                totalPaOk, totalPa, tauxPaOk);

        return MonthlyMetricsDto.builder()
                .month(month)
                .totalPa(totalPa)
                .totalPaOk(totalPaOk)
                .totalPaKo(totalPaKo)
                .tauxPaOk(tauxPaOk)
                .tendances(tendances)
                .top5ChampErreur(top5)
                .build();
    }

    // ==========================================
    // UTILS
    // ==========================================
    private Map<String, FieldAccuracyDto> calculateFieldAccuracy(
            List<QualityControl> reports) {

        // Map : field → {totalComparisons, totalKo}
        Map<String, int[]> fieldStats = new LinkedHashMap<>();

        for (QualityControl report : reports) {
            if (report.getDiffDetails() == null) continue;

            try {
                List<Map<String, Object>> diffs = objectMapper.readValue(
                        report.getDiffDetails(),
                        new TypeReference<>() {});

                // Collecter tous les champs comparés
                Set<String> allFields = getAllComparedFields(report);

                // Marquer les champs en erreur
                Set<String> errorFields = diffs.stream()
                        .map(d -> (String) d.get("field"))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                // Mettre à jour les stats
                for (String field : allFields) {
                    fieldStats.computeIfAbsent(field, k -> new int[]{0, 0});
                    fieldStats.get(field)[0]++; // total
                    if (errorFields.contains(field)) {
                        fieldStats.get(field)[1]++; // ko
                    }
                }

            } catch (Exception e) {
                log.error("❌ Erreur parsing diffDetails: {}", e.getMessage());
            }
        }

        // Construire les DTOs
        Map<String, FieldAccuracyDto> result = new LinkedHashMap<>();
        fieldStats.forEach((field, stats) -> {
            int total = stats[0];
            int ko = stats[1];
            int ok = total - ko;
            double accuracy = total > 0
                    ? Math.round((double) ok / total * 10000.0) / 100.0
                    : 100.0;

            result.put(field, FieldAccuracyDto.builder()
                    .field(field)
                    .totalComparisons(total)
                    .totalOk(ok)
                    .totalKo(ko)
                    .accuracy(accuracy)
                    .build());
        });

        return result;
    }

    private Set<String> getAllComparedFields(QualityControl report) {
        // Champs fixes qu'on compare toujours
        Set<String> fields = new LinkedHashSet<>();
        fields.add("data.buyDate");
        fields.add("data.buyHour");
        fields.add("data.total");
        fields.add("data.totalMax");
        fields.add("data.articleCount");
        fields.add("data.shop.sign");
        fields.add("data.shop.city");
        fields.add("data.shop.postalCode");
        fields.add("data.shop.address");
        fields.add("data.shop.phone");

        // Ajouter les champs items depuis diffDetails
        if (report.getDiffDetails() != null) {
            try {
                List<Map<String, Object>> diffs = objectMapper.readValue(
                        report.getDiffDetails(),
                        new TypeReference<>() {});
                diffs.stream()
                        .map(d -> (String) d.get("field"))
                        .filter(f -> f != null && f.startsWith("items["))
                        .forEach(fields::add);
            } catch (Exception ignored) {}
        }

        return fields;
    }
}