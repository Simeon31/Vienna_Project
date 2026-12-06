package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.WaveStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "optimization_waves")
public class OptimizationWaveEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WaveStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ElementCollection
    @CollectionTable(
            name = "optimization_wave_orders",
            joinColumns = @JoinColumn(name = "wave_id")
    )
    @Column(name = "order_id", nullable = false)
    private List<Long> orderIds = new ArrayList<>();

    protected OptimizationWaveEntity() {
    }

    public OptimizationWaveEntity(
            Long id,
            WaveStatus status,
            LocalDateTime createdAt,
            List<Long> orderIds) {

        this.id = id;
        this.status = status;
        this.createdAt = createdAt;
        this.orderIds = new ArrayList<>(orderIds);
    }

    public Long getId() {
        return id;
    }

    public WaveStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Long> getOrderIds() {
        return orderIds;
    }
}
