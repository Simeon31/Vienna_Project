import type { Page } from '../../../types/page';
import type { Warehouse, WarehouseInput, WarehouseStats } from '../types';
import { apiFetch } from '../../../api/apiFetch';

/** Thrown when the backend refuses to deactivate because the warehouse still has active shipments (409). */
export class WarehouseHasActiveShipmentsError extends Error {}

/** Thrown when the backend answers 404 for a warehouse id. */
export class WarehouseNotFoundError extends Error {}

/** Thrown when the backend rejects the input (400). Its message is meant for the user. */
export class WarehouseValidationError extends Error {}

export async function getWarehouses(): Promise<Warehouse[]> {
    const response = await apiFetch('/api/warehouses');

    if (!response.ok) {
        throw new Error(`Failed to load warehouses (${response.status})`);
    }

    return response.json();
}

export async function getWarehouse(id: number): Promise<Warehouse> {
    const response = await apiFetch(`/api/warehouses/${id}`);

    if (response.status === 404) {
        throw new WarehouseNotFoundError(`Warehouse ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to load warehouse (${response.status})`);
    }

    return response.json();
}

export interface WarehouseSearchParams {
    search: string;
    /** true = only active, false = only inactive, undefined = all. */
    active?: boolean;
    page: number;
    size: number;
}

export async function searchWarehouses(params: WarehouseSearchParams): Promise<Page<Warehouse>> {
    const query = new URLSearchParams({
        search: params.search,
        page: String(params.page),
        size: String(params.size),
    });
    if (params.active !== undefined) {
        query.set('active', String(params.active));
    }

    const response = await apiFetch(`/api/warehouses/search?${query}`);

    if (!response.ok) {
        throw new Error(`Failed to search warehouses (${response.status})`);
    }

    return response.json();
}

export async function getWarehouseStats(): Promise<WarehouseStats> {
    const response = await apiFetch('/api/warehouses/stats');

    if (!response.ok) {
        throw new Error(`Failed to load warehouse figures (${response.status})`);
    }

    return response.json();
}

export async function createWarehouse(input: WarehouseInput): Promise<Warehouse> {
    const response = await apiFetch('/api/warehouses', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    if (response.status === 400) {
        // The backend explains what is wrong, e.g. "Warehouse name is required"
        const message = await response.text();
        throw new WarehouseValidationError(message || 'Please check your input.');
    }
    if (!response.ok) {
        throw new Error(`Failed to create warehouse (${response.status})`);
    }

    return response.json();
}

export async function updateWarehouse(id: number, input: WarehouseInput): Promise<Warehouse> {
    const response = await apiFetch(`/api/warehouses/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    if (response.status === 400) {
        const message = await response.text();
        throw new WarehouseValidationError(message || 'Please check your input.');
    }
    if (response.status === 404) {
        throw new WarehouseNotFoundError(`Warehouse ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to update warehouse (${response.status})`);
    }

    return response.json();
}

export async function activateWarehouse(id: number): Promise<Warehouse> {
    const response = await apiFetch(`/api/warehouses/${id}/activate`, { method: 'PATCH' });

    if (!response.ok) {
        throw new Error(`Failed to activate warehouse (${response.status})`);
    }

    return response.json();
}

export async function deactivateWarehouse(id: number): Promise<Warehouse> {
    const response = await apiFetch(`/api/warehouses/${id}/deactivate`, { method: 'PATCH' });

    if (response.status === 409) {
        throw new WarehouseHasActiveShipmentsError(await response.text());
    }
    if (!response.ok) {
        throw new Error(`Failed to deactivate warehouse (${response.status})`);
    }

    return response.json();
}