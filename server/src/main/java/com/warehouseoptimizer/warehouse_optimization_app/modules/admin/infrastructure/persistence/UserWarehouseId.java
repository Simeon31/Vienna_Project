package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import java.io.Serializable;
import java.util.Objects;

public class UserWarehouseId implements Serializable {

    private Integer userId;
    private Long warehouseId;

    public UserWarehouseId() {
    }

    public UserWarehouseId(Integer userId, Long warehouseId) {
        this.userId = userId;
        this.warehouseId = warehouseId;
    }

    public Integer getUserId() {
        return userId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserWarehouseId that)) return false;

        return Objects.equals(userId, that.userId)
                && Objects.equals(warehouseId, that.warehouseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, warehouseId);
    }
}
