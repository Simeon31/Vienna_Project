package com.warehouseoptimizer.warehouse_optimization_app.shared;

import java.util.List;
import java.util.function.Function;

/** One page of a longer result list. Independent of Spring, so services and ports can use it. */
public record PageResult<T>(List<T> items, int page, int size, long totalItems) {

    public PageResult {
        items = List.copyOf(items);
    }

    public int totalPages() {
        return size == 0 ? 0 : (int) Math.ceil((double) totalItems / size);
    }

    /** The same page with every item converted, e.g. from domain objects to responses. */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(items.stream().map(mapper).toList(), page, size, totalItems);
    }
}