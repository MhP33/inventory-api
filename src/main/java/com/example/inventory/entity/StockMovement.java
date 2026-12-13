package com.example.inventory.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class StockMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType movementType;

    @Column(nullable = false)
    private Integer amount;

    @Column(name = "createdAt" , nullable = false, updatable = false)
    private LocalDateTime createdAt ;

    @PrePersist
    protected void createdAt(){
        this.createdAt = LocalDateTime.now();
    }
}
