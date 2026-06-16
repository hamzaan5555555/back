package com.exia.hcd.cq.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SamplingConfigDto {
    private Long id;
    private Double samplingRate;
    private Integer minSampleSize;
    private Integer maxLinesExcluded;
    private Integer smallTicketMax;
    private Integer mediumTicketMax;
    private Integer largeTicketMax;
    private Boolean jplus1Enabled;
    private String updatedAt;
    private String updatedBy;
    private Integer jplus1Days;
    private Boolean weekendForwardEnabled;
}