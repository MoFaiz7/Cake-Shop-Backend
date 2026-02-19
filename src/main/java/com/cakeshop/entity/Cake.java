package com.cakeshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "cakes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    private String ingredients;

    @Column(nullable = false)
    private BigDecimal basePrice;

    private String imageUrl;

    // Dietary options
    @Builder.Default
    private boolean eggless = false;

    @Builder.Default
    private boolean vegan = false;

    @Builder.Default
    private boolean glutenFree = false;

    @Builder.Default
    private boolean sugarFree = false;

    @Builder.Default
    private boolean active = true;

    private Integer minServings;
    private Integer maxServings;

    @Builder.Default
    private Double averageRating = 0.0;

    @Builder.Default
    private Integer reviewCount = 0;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flavor_id")
    private Flavor primaryFlavor;

    @ManyToMany
    @JoinTable(name = "cake_occasions", joinColumns = @JoinColumn(name = "cake_id"), inverseJoinColumns = @JoinColumn(name = "occasion_id"))
    @Builder.Default
    private Set<Occasion> occasions = new HashSet<>();

    @OneToMany(mappedBy = "cake", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CakeVariant> variants = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "cake_addons", joinColumns = @JoinColumn(name = "cake_id"), inverseJoinColumns = @JoinColumn(name = "addon_id"))
    @Builder.Default
    private Set<Addon> availableAddons = new HashSet<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to add variant
    public void addVariant(CakeVariant variant) {
        variants.add(variant);
        variant.setCake(this);
    }

    public void removeVariant(CakeVariant variant) {
        variants.remove(variant);
        variant.setCake(null);
    }
}
