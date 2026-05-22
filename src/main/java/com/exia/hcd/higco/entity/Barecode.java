package com.exia.hcd.higco.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "barecodes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Barecode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String data;
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id")
    private Image image;
}