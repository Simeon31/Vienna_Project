import type { Store } from '../types';
import { apiFetch } from '../../../api/apiFetch';

export async function getStores(): Promise<Store[]> {
    const response = await apiFetch('/api/inventory');

    if (!response.ok) {
        throw new Error(`Failed to load stores (${response.status})`);
    }

    return response.json();
}