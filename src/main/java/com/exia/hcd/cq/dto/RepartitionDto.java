package com.exia.hcd.cq.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepartitionDto {
    private int petits;
    private int moyens;
    private int grands;
}