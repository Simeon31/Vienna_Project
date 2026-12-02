/** A product as returned by the backend. */
export interface Product {
    id: number;
    sku: string;
    name: string;
    category: string | null;
    lengthCm: number;
    widthCm: number;
    heightCm: number;
    weightKg: number;
    volumeM3: number;
    active: boolean;
}

/** Data sent to the backend when creating or updating a product. */
export interface ProductInput {
    sku: string;
    name: string;
    category: string | null;
    lengthCm: number;
    widthCm: number;
    heightCm: number;
    weightKg: number;
}

/** What the form fields hold: always text, converted to numbers on submit. */
export interface ProductFormValues {
    sku: string;
    name: string;
    category: string;
    lengthCm: string;
    widthCm: string;
    heightCm: string;
    weightKg: string;
}

/** Figures over all products, counted by the backend. */
export interface ProductStats {
    total: number;
    active: number;
    categories: number;
}