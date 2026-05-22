package com.exia.hcd.cq.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private String brand;
    private String category;
    private String brandUid;
    private String categoryUid;
}