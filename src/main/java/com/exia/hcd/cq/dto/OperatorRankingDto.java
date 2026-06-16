package com.exia.hcd.cq.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OperatorRankingDto {
    private String operatorName;
    private int totalPa;
    private int totalPaOk;
    private int totalPaKo;
    private double accuracy;
    private int rank;
}