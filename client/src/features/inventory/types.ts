/** A store as the backend returns it. */
export interface Store {
    id: number;
    name: string;
    address: string;
    city: string;
    /** The backend stores the warehouse id as text, e.g. "3". */
    warehouseId: string;
    capacityM3: number;
    latitude: number;
    longitude: number;
}

/** What the backend expects when creating or updating a store. */
export type StoreInput = Omit<Store, 'id'>;
