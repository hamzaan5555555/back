package com.exia.hcd.cq.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyMetricsDto {
    private String month;
    private int totalPa;
    private int totalPaOk;
    private int totalPaKo;
    private double tauxPaOk;
    private List<DailyTrendDto> tendances;
    private List<FieldAccuracyDto> top5ChampErreur;
}