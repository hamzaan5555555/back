package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldAccuracyDto {
    private String field;
    private int totalComparisons;
    private int totalOk;
    private int totalKo;
    private double accuracy;
}