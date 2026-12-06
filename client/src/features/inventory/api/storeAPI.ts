import type { Store, StoreInput } from '../types';
import { apiFetch } from '../../../api/apiFetch';

/** Thrown when the backend rejects the input (400). Its message is meant for the user. */
export class StoreValidationError extends Error {}

/** Thrown when the backend answers 404 for a store id. */
export class StoreNotFoundError extends Error {}

/** Thrown when a store cannot be deleted because orders still refer to it (409). */
export class StoreInUseError extends Error {}

export async function getStores(): Promise<Store[]> {
    const response = await apiFetch('/api/inventory');

    if (!response.ok) {
        throw new Error(`Failed to load stores (${response.status})`);
    }

    return response.json();
}

export async function getStore(id: number): Promise<Store> {
    const response = await apiFetch(`/api/inventory/${id}`);

    if (response.status === 404) {
        throw new StoreNotFoundError(`Store ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to load store (${response.status})`);
    }

    return response.json();
}

export async function createStore(input: StoreInput): Promise<Store> {
    const response = await apiFetch('/api/inventory', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    if (response.status === 400) {
        // The backend explains what is wrong, e.g. "Store name is required"
        const message = await response.text();
        throw new StoreValidationError(message || 'Please check your input.');
    }
    if (!response.ok) {
        throw new Error(`Failed to create store (${response.status})`);
    }

    return response.json();
}

export async function updateStore(id: number, input: StoreInput): Promise<Store> {
    const response = await apiFetch(`/api/inventory/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    if (response.status === 400) {
        const message = await response.text();
        throw new StoreValidationError(message || 'Please check your input.');
    }
    if (response.status === 404) {
        throw new StoreNotFoundError('This store no longer exists.');
    }
    if (!response.ok) {
        throw new Error(`Failed to update store (${response.status})`);
    }

    return response.json();
}

export async function deleteStore(id: number): Promise<void> {
    const response = await apiFetch(`/api/inventory/${id}`, { method: 'DELETE' });

    if (response.status === 409) {
        throw new StoreInUseError(await response.text());
    }
    if (response.status === 404) {
        throw new StoreNotFoundError('This store no longer exists.');
    }
    if (!response.ok) {
        throw new Error(`Failed to delete store (${response.status})`);
    }
}
