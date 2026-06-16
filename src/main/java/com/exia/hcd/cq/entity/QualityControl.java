package com.exia.hcd.cq.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "quality_control")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QualityControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "production_uid")
    private UUID productionUid;

    @Column(name = "qc_uid")
    private UUID qcUid;

    @Column(name = "operation")
    private String operation;

    @Column(name = "status_match")
    private String statusMatch;        // "OK" ou "KO"

    @Column(name = "diff_count_total")
    private Integer diffCountTotal;

    // ✅ رديناها String باش تقبل التحويل لي درنا بـ objectMapper
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "diff_details", columnDefinition = "jsonb")
    private String diffDetails;        // JSON des différences

    // ✅ رديناها String
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "production_json", columnDefinition = "jsonb")
    private String productionJson;

    // ✅ رديناها String
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "qc_json", columnDefinition = "jsonb")
    private String qcJson;

    @Column(name = "qc_operator")
    private String qcOperator;

    @Column(name = "sample_date")
    private LocalDate sampleDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}