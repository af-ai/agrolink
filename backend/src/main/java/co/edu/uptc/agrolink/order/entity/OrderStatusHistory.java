package com.agrolink.order.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Audit log of every status change applied to an OrderRequest.
 */
@Entity
@Table(name = "order_status_history")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_request_id", nullable = false)
    private OrderRequest orderRequest;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private OrderStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus newStatus;

    @Column(nullable = false)
    private Long changedByUserId;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime changedAt;

    @PrePersist
    void onCreate() {
        this.changedAt = OffsetDateTime.now();
    }
}
