package com.exia.hcd.cq.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sampling_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SamplingConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sampling_rate")
    private Double samplingRate; // 0.01 = 1%

    @Column(name = "min_sample_size")
    private Integer minSampleSize; // minimum 1

    @Column(name = "max_lines_excluded")
    private Integer maxLinesExcluded; // > 100 exclus

    @Column(name = "small_ticket_max")
    private Integer smallTicketMax; // < 20

    @Column(name = "medium_ticket_max")
    private Integer mediumTicketMax; // 20-40

    @Column(name = "large_ticket_max")
    private Integer largeTicketMax; // 41-100

    @Column(name = "jplus1_enabled")
    private Boolean jplus1Enabled; // J+1 activation

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "jplus1_days")
    private Integer jplus1Days; // nombre de jours offset (default: 1)

    @Column(name = "weekend_forward_enabled")
    private Boolean weekendForwardEnabled; // pousser au prochain jour ouvré
}