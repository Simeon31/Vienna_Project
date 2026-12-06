export interface Account {
    id: number;
    username: string;
    email: string;
    active: boolean;
    roleId: number;
}

export interface Role {
    id: number;
    name: string;
}

export const ROLES: Role[] = [
    { id: 1, name: 'Admin' },
    { id: 2, name: 'Manager' },
    { id: 3, name: 'Employee' },
];

export const ADMIN_ROLE_ID = 1;
export const MANAGER_ROLE_ID = 2;
export const EMPLOYEE_ROLE_ID = 3;

export const WAREHOUSE_MANAGEMENT = 'WAREHOUSE_MANAGEMENT';
export const STORE_BRANCH_MANAGEMENT = 'STORE_BRANCH_MANAGEMENT';

export interface AccountFormValues {
    username: string;
    email: string;
    password: string;
    roleId: string;
}

export interface CreateAccountInput {
    username: string;
    email: string;
    password: string;
    roleId: number;
}

export interface EditAccountInput {
    username: string;
    email: string;
}

export function getRoleName(roleId: number): string {
    const role = ROLES.find((r) => r.id === roleId);
    return role ? role.name : 'Unknown';
}
