package com.exia.hcd.cq.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SampleResultDto {
    private String date;
    private String processedAt;
    private int totalEligible;
    private List<String> selectedUids;
    private int sampleSize;
    private int selected;
    private int errors;
    private RepartitionDto repartition;
}