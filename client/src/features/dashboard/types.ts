export interface DashboardStats {
    /** null when the user is not allowed to see accounts. */
    totalAccounts: number | null;
    activeAccounts: number | null;
    totalWarehouses: number;
    activeWarehouses: number;
    warehousesNearCapacity: number;
}

export interface WarehouseCapacity {
    id: number;
    name: string;
    location: string;
    occupiedPercent: number;
    reservedPercent: number;
}

export interface AccountDistribution {
    managers: number;
    employees: number;
}