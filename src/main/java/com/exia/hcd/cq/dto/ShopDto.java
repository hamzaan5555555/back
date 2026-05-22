package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShopDto {
    private String sign;
    private String subSign;
    private String city;
    private String postalCode;
    private String address;
    private String phone;
    private String geoLocation;
}