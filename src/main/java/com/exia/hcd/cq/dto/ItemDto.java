package com.exia.hcd.cq.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemDto {
    private String id;
    private String rawLabel;
    private String shortLabel;
    private Long quantity;
    private BigDecimal unitPrice;
    private BigDecimal price;
    private String gtin;
    private ProductDto product;
}