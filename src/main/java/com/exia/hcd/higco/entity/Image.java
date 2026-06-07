package com.exia.hcd.higco.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String uid;
    private String name;

    @Column(name = "image_type")
    private String imageType;

    @Column(name = "page_count")
    private String pageCount;

    @Column(name = "operations_uid")
    private String operationsUid;

    @Column(name = "status_moderation")
    private String statusModeration;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "send_by")
    private String sendBy;

    @Column(name = "buy_date")
    private String buyDate;

    @Column(name = "buy_hour")
    private String buyHour;

    private BigDecimal total;

    @Column(name = "total_max")
    private BigDecimal totalMax;

    @Column(name = "article_count")
    private Long articleCount;

    private String sign;

    @Column(name = "sub_sign")
    private String subSign;

    private String city;

    @Column(name = "postal_code")
    private String postalCode;

    private String address;
    private String phone;

    @Column(name = "geo_location")
    private String geoLocation;

    @Column(name = "dominant_language")
    private String dominantLanguage;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "campaign_uid")
    private String campaignUid;

    @Column(name = "process_report")
    private String processReport;

    @OneToMany(mappedBy = "image", fetch = FetchType.LAZY)
    private List<Product> products;

    @OneToMany(mappedBy = "image", fetch = FetchType.LAZY)
    private List<Barecode> barecodes;





}