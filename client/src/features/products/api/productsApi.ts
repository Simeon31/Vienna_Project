import type { Page } from '../../../types/page';
import type { Product, ProductInput, ProductStats } from '../types';
import { apiFetch } from '../../../api/apiFetch';

/** Thrown when the backend answers 404 for a product id. */
export class ProductNotFoundError extends Error {}

/** Thrown when the backend rejects the input (400). Its message is meant for the user. */
export class ProductValidationError extends Error {}

/** Thrown when another product already uses the SKU (409). Its message is meant for the user. */
export class ProductSkuConflictError extends Error {}

export async function getProducts(): Promise<Product[]> {
    const response = await apiFetch('/api/products');

    if (!response.ok) {
        throw new Error(`Failed to load products (${response.status})`);
    }

    return response.json();
}

export interface ProductSearchParams {
    search: string;
    /** true = only active, false = only inactive, undefined = all. */
    active?: boolean;
    /** Exact category, or undefined for all categories. */
    category?: string;
    page: number;
    size: number;
}

export async function searchProducts(params: ProductSearchParams): Promise<Page<Product>> {
    const query = new URLSearchParams({
        search: params.search,
        page: String(params.page),
        size: String(params.size),
    });
    if (params.active !== undefined) {
        query.set('active', String(params.active));
    }
    if (params.category !== undefined) {
        query.set('category', params.category);
    }

    const response = await apiFetch(`/api/products/search?${query}`);

    if (!response.ok) {
        throw new Error(`Failed to search products (${response.status})`);
    }

    return response.json();
}

export async function getProductStats(): Promise<ProductStats> {
    const response = await apiFetch('/api/products/stats');

    if (!response.ok) {
        throw new Error(`Failed to load product figures (${response.status})`);
    }

    return response.json();
}

export async function getCategories(): Promise<string[]> {
    const response = await apiFetch('/api/products/categories');

    if (!response.ok) {
        throw new Error(`Failed to load categories (${response.status})`);
    }

    return response.json();
}

export async function getProduct(id: number): Promise<Product> {
    const response = await apiFetch(`/api/products/${id}`);

    if (response.status === 404) {
        throw new ProductNotFoundError(`Product ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to load product (${response.status})`);
    }

    return response.json();
}

export async function createProduct(input: ProductInput): Promise<Product> {
    const response = await apiFetch('/api/products', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    await throwForInputErrors(response);
    if (!response.ok) {
        throw new Error(`Failed to create product (${response.status})`);
    }

    return response.json();
}

export async function updateProduct(id: number, input: ProductInput): Promise<Product> {
    const response = await apiFetch(`/api/products/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    await throwForInputErrors(response);
    if (response.status === 404) {
        throw new ProductNotFoundError(`Product ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to update product (${response.status})`);
    }

    return response.json();
}

export async function activateProduct(id: number): Promise<Product> {
    return changeActiveStatus(id, 'activate');
}

export async function deactivateProduct(id: number): Promise<Product> {
    return changeActiveStatus(id, 'deactivate');
}

async function changeActiveStatus(id: number, action: 'activate' | 'deactivate'): Promise<Product> {
    const response = await apiFetch(`/api/products/${id}/${action}`, { method: 'PATCH' });

    if (response.status === 404) {
        throw new ProductNotFoundError(`Product ${id} not found`);
    }
    if (!response.ok) {
        throw new Error(`Failed to ${action} product (${response.status})`);
    }

    return response.json();
}

/** Turns 400 and 409 into errors whose message can be shown to the user. */
async function throwForInputErrors(response: Response): Promise<void> {
    if (response.status === 400) {
        // The backend explains what is wrong, e.g. "Product SKU is required"
        const message = await response.text();
        throw new ProductValidationError(message || 'Please check your input.');
    }
    if (response.status === 409) {
        throw new ProductSkuConflictError('Another product already uses this SKU.');
    }
}