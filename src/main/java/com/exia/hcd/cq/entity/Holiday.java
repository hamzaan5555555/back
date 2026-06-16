package com.exia.hcd.cq.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "holiday")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Holiday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "holiday_date", nullable = false, unique = true)
    private LocalDate holidayDate;

    @Column(name = "label")
    private String label;

    @Column(name = "action")
    private String action; // "SKIP" ou "PROCESS_NEXT"

    @Column(name = "alert_level")
    private String alertLevel; // "INFO", "WARNING", "CRITICAL"
}