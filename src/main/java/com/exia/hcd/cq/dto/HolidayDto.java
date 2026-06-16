package com.exia.hcd.cq.dto;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HolidayDto {
    private Long id;
    private LocalDate holidayDate;
    private String label;
    private String action;
    private String alertLevel;
}