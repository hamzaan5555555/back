package com.exia.hcd.moderation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "receipt")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID uid;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_page_count")
    private Integer filePageCount;

    private String operation;
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "update_at")
    private LocalDateTime updateAt;

    @Column(name = "send_by")
    private String sendBy;

    @Column(name = "is_current")
    private Boolean isCurrent;

    private Integer version;

    @Column(name = "process_status")
    private Integer processStatus;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    // ✅ التعديل: String باش نقراوه كنص ونتفاداو مشاكل Désérialisation
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String json;

    // زيد هادو لتحت كاع فـ Receipt.java
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String actions;
}