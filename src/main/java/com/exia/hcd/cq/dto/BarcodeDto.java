package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BarcodeDto {
    private String type;
    private String data;
}