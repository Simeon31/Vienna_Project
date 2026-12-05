package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "user_warehouse")
@IdClass(UserWarehouseId.class)
public class UserWarehouseEntity {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @Id
    @Column(name = "warehouse_id")
    private Long warehouseId;

    protected UserWarehouseEntity() {
    }

    public UserWarehouseEntity(Integer userId, Long warehouseId) {
        this.userId = userId;
        this.warehouseId = warehouseId;
    }

    public Integer getUserId() {
        return userId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }
}
