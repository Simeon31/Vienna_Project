import type { AccountDistribution, DashboardStats, WarehouseCapacity } from '../types';
import { getWarehouses } from '../../warehouses/api/warehousesApi';
import { getCommittedPercent, getSampleUtilization, isNearCapacity } from '../../warehouses/capacity';
import { getAccounts } from '../../accounts/api/accountsApi';
import { EMPLOYEE_ROLE_ID, MANAGER_ROLE_ID } from '../../accounts/types';


/** Key figures; account figures only when includeAccounts is true (admins). */
export async function getDashboardStats(includeAccounts: boolean): Promise<DashboardStats> {
    const [warehouses, accounts] = await Promise.all([
        getWarehouses(),
        includeAccounts ? getAccounts() : Promise.resolve(null),
    ]);
    const activeWarehouses = warehouses.filter((warehouse) => warehouse.active);

    return {
        totalAccounts: accounts ? accounts.length : null,
        activeAccounts: accounts ? accounts.filter((account) => account.active).length : null,
        totalWarehouses: warehouses.length,
        activeWarehouses: activeWarehouses.length,
        warehousesNearCapacity: warehouses.filter(isNearCapacity).length,
    };
}

export async function getWarehouseCapacities(): Promise<WarehouseCapacity[]> {
    const warehouses = await getWarehouses();

    return warehouses
        .filter((warehouse) => warehouse.active)
        .map((warehouse) => {
            const utilization = getSampleUtilization(warehouse.id);
            return {
                id: warehouse.id,
                name: warehouse.name,
                location: warehouse.address,
                ...utilization,
            };
        })
        .sort((a, b) => getCommittedPercent(b) - getCommittedPercent(a));
}

/** Managers and employees among all accounts. Admins only. */
export async function getAccountDistribution(): Promise<AccountDistribution> {
    const accounts = await getAccounts();

    return {
        managers: accounts.filter((account) => account.roleId === MANAGER_ROLE_ID).length,
        employees: accounts.filter((account) => account.roleId === EMPLOYEE_ROLE_ID).length,
    };
}