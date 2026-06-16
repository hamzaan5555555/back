package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyTrendDto {
    private String date;
    private int totalPa;
    private int totalPaOk;
    private double tauxPaOk;
}