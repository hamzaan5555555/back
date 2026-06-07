package com.exia.hcd.cq.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparisonResultDto {
    private String uid;
    private String statusMatch;      // "OK" ou "KO"
    private String flag;             // "GREEN" ou "RED"
    private int diffCountTotal;
    private List<FieldDiffDto> differences;
    private String comparedAt;
}