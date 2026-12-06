import type { CurrentUser, Role } from './types';

// The same rules as in the backend's WebSecurityConfig. The backend enforces them;
// the frontend only uses them to hide what someone cannot use anyway.

export const ROLE_LABELS: Record<Role, string> = {
    ADMIN: 'Admin',
    MANAGER: 'Manager',
    EMPLOYEE: 'Employee',
};

export function canManageAccounts(user: CurrentUser): boolean {
    return user.role === 'ADMIN';
}

export function canChangeWarehouses(user: CurrentUser): boolean {
    return user.role === 'ADMIN' || user.permissions.includes('WAREHOUSE_MANAGEMENT');
}

export function canChangeStores(user: CurrentUser): boolean {
    return user.role === 'ADMIN' || user.permissions.includes('STORE_BRANCH_MANAGEMENT');
}

export function canDecidePlans(user: CurrentUser): boolean {
    return user.role === 'ADMIN' || user.role === 'MANAGER';
}