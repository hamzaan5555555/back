package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldDiffDto {
    private String field;        // nom du champ
    private Object prodValue;    // valeur Production
    private Object qcValue;      // valeur QC
}