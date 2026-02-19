package com.cakeshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cake_variants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CakeVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String size; // "500g", "1kg", "2kg"

    @Column(nullable = false)
    private BigDecimal price;

    private Integer servings;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cake_id", nullable = false)
    private Cake cake;
}
