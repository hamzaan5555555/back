package com.exia.hcd.higco.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "raw_label")
    private String rawLabel;

    @Column(name = "short_label")
    private String shortLabel;

    private Long quantity;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    private BigDecimal price;
    private String gtin;
    private String brand;
    private String category;

    @Column(name = "brand_uid")
    private String brandUid;

    @Column(name = "category_uid")
    private String categoryUid;

    private BigDecimal mass;

    @Column(name = "package_unity")
    private String packageUnity;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id")
    private Image image;
}