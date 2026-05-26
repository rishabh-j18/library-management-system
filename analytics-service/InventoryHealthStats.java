package com.tcs.lms.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Inventory health snapshot (spec 5.5 / AN-06). */
@Entity
@Table(name = "inventory_health_stats")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InventoryHealthStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Double healthScore;
    private Integer available;
    private Integer issued;
    private Integer damaged;
    private Integer lost;
    private Instant computedAt;
}
