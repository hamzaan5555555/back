package com.exia.hcd.cq.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true) // ✅ Ignore les champs inconnus
public class ReceiptJsonDto {
    private String uid;
    private String status;
    private String processReport;
    private String dominantLanguage;
    private String imageUrl;
    private String campaignUid;
    private DataDto data;
    private List<ItemDto> items;
    private List<BarcodeDto> barcodes;
}