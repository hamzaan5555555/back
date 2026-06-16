package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.OperatorRankingDto;
import com.exia.hcd.cq.entity.QualityControl;
import com.exia.hcd.cq.repository.QualityControlRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqOperatorService {

    private final QualityControlRepository qualityControlRepository;
    private final ObjectMapper objectMapper;

    public List<OperatorRankingDto> getOperatorRanking(
            String dateFrom, String dateTo) {

        List<QualityControl> reports = qualityControlRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(r -> {
                    if (dateFrom != null && dateTo != null && r.getSampleDate() != null) {
                        LocalDate from = LocalDate.parse(dateFrom);
                        LocalDate to = LocalDate.parse(dateTo);
                        return !r.getSampleDate().isBefore(from) &&
                                !r.getSampleDate().isAfter(to);
                    }
                    return true;
                })
                .toList();

        // Grouper par opérateur QC
        Map<String, List<QualityControl>> byOperator = reports.stream()
                .collect(Collectors.groupingBy(r ->
                        r.getQcOperator() != null ? r.getQcOperator() : "Inconnu"));

        // Calculer accuracy par opérateur
        List<OperatorRankingDto> ranking = new ArrayList<>();
        byOperator.forEach((operator, ops) -> {
            int total = ops.size();
            int ok = (int) ops.stream()
                    .filter(r -> "OK".equals(r.getStatusMatch()))
                    .count();
            int ko = total - ok;
            double accuracy = total > 0
                    ? Math.round((double) ok / total * 1000.0) / 10.0
                    : 0.0;

            ranking.add(OperatorRankingDto.builder()
                    .operatorName(operator)
                    .totalPa(total)
                    .totalPaOk(ok)
                    .totalPaKo(ko)
                    .accuracy(accuracy)
                    .build());
        });

        // Trier par accuracy décroissante + ajouter rank
        ranking.sort(Comparator.comparingDouble(
                OperatorRankingDto::getAccuracy).reversed());
        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setRank(i + 1);
        }

        return ranking;
    }

    public Map<String, Object> getAiAccuracy(String dateFrom, String dateTo) {
        List<QualityControl> reports = qualityControlRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(r -> {
                    if (dateFrom != null && dateTo != null && r.getSampleDate() != null) {
                        LocalDate from = LocalDate.parse(dateFrom);
                        LocalDate to = LocalDate.parse(dateTo);
                        return !r.getSampleDate().isBefore(from) &&
                                !r.getSampleDate().isAfter(to);
                    }
                    return true;
                })
                .toList();

        int total = reports.size();
        int ok = (int) reports.stream()
                .filter(r -> "OK".equals(r.getStatusMatch()))
                .count();
        double accuracy = total > 0
                ? Math.round((double) ok / total * 1000.0) / 10.0
                : 0.0;

        // Champs les plus en erreur
        Map<String, Integer> fieldErrors = new LinkedHashMap<>();
        for (QualityControl r : reports) {
            if (r.getDiffDetails() == null) continue;
            try {
                List<Map<String, Object>> diffs = objectMapper.readValue(
                        r.getDiffDetails(), new TypeReference<>() {});
                diffs.forEach(d -> {
                    String field = (String) d.get("field");
                    if (field != null) {
                        fieldErrors.merge(field, 1, Integer::sum);
                    }
                });
            } catch (Exception ignored) {}
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalPa", total);
        result.put("totalPaOk", ok);
        result.put("totalPaKo", total - ok);
        result.put("globalAccuracy", accuracy);
        result.put("topFieldErrors", fieldErrors.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(e -> Map.of("field", e.getKey(), "count", e.getValue()))
                .toList());
        return result;
    }
}