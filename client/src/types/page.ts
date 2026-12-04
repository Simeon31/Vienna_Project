/** One page of a longer list, as returned by the backend's search endpoints. */
export interface Page<T> {
    items: T[];
    /** Zero-based index of this page. */
    page: number;
    size: number;
    totalItems: number;
    totalPages: number;
}