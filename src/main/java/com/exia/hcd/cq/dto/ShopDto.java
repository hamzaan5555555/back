package com.exia.hcd.cq.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShopDto {
    private String sign;
    private String subSign;
    private String city;
    private String postalCode;
    private String address;
    private String phone;
    private String geoLocation;
}