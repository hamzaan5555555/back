package com.exia.hcd.cq.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyMetricsDto {
    private String date;
    private int totalPa;
    private int totalPaOk;
    private int totalPaKo;
    private double tauxPaOk;
    private Map<String, FieldAccuracyDto> fieldAccuracy;
    private List<FieldAccuracyDto> top5ChampErreur;
}