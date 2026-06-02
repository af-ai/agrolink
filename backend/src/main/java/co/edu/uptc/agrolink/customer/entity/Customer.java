package com.agrolink.customer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Lightweight CRM record kept by a provider about farmers who contacted them.
 * Populated automatically when an OrderRequest is created.
 */
@Entity
@Table(name = "customers", uniqueConstraints = @UniqueConstraint(columnNames = {"provider_id", "farmer_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "farmer_id", nullable = false)
    private Long farmerId;

    @Column(nullable = false, length = 150)
    private String farmerName;

    @Column(length = 150)
    private String farmerEmail;

    @Column(length = 30)
    private String farmerPhone;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRequests = 0;

    @Column
    private OffsetDateTime lastContactAt;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }
}
