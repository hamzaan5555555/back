package com.exia.hcd.cq.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataDto {
    private String buyDate;
    private String buyHour;
    private Long articleCount;
    private BigDecimal total;
    private BigDecimal totalMax;
    private ShopDto shop;
}