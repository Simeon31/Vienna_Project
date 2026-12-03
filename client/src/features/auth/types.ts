export type Role = 'ADMIN' | 'MANAGER' | 'EMPLOYEE';

/** The logged-in user, as returned by GET /api/auth/me. */
export interface CurrentUser {
    username: string;
    role: Role;
    /** e.g. WAREHOUSE_MANAGEMENT, STORE_BRANCH_MANAGEMENT */
    permissions: string[];
}