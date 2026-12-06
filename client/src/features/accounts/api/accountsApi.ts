import type { Account, CreateAccountInput, EditAccountInput } from '../types';
import { apiFetch } from '../../../api/apiFetch';

export class AccountNotFoundError extends Error {}

export class AccountValidationError extends Error {}

const BASE_URL = '/api/admin/accounts';

export async function getAccounts(): Promise<Account[]> {
    const response = await apiFetch(BASE_URL);

    if (!response.ok) {
        throw new Error(`Failed to load accounts (${response.status})`);
    }

    return response.json();
}

export async function getAccount(id: number): Promise<Account> {
    const response = await apiFetch(`${BASE_URL}/${id}`);

    await checkResponse(response, 'load account');
    return response.json();
}

export async function createAccount(input: CreateAccountInput): Promise<Account> {
    const response = await apiFetch(BASE_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    await checkResponse(response, 'create account');
    return response.json();
}

export async function updateAccount(id: number, input: EditAccountInput): Promise<Account> {
    const response = await apiFetch(`${BASE_URL}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
    });

    await checkResponse(response, 'update account');
    return response.json();
}

export async function changePassword(id: number, password: string): Promise<void> {
    const response = await apiFetch(`${BASE_URL}/${id}/password`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ password }),
    });

    await checkResponse(response, 'change password');
}

export async function activateAccount(id: number): Promise<Account> {
    const response = await apiFetch(`${BASE_URL}/${id}/activate`, { method: 'PATCH' });

    await checkResponse(response, 'activate account');
    return response.json();
}

export async function deactivateAccount(id: number): Promise<Account> {
    const response = await apiFetch(`${BASE_URL}/${id}/deactivate`, { method: 'PATCH' });

    await checkResponse(response, 'deactivate account');
    return response.json();
}

export async function assignRole(id: number, roleId: number): Promise<Account> {
    const response = await apiFetch(`${BASE_URL}/${id}/role`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ roleId }),
    });

    await checkResponse(response, 'assign role');
    return response.json();
}

export async function assignPermissions(id: number, permissions: string[]): Promise<void> {
    const response = await apiFetch(`${BASE_URL}/${id}/permissions`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ permissions }),
    });

    await checkResponse(response, 'assign permissions');
}

export async function getPermissions(id: number): Promise<string[]> {
    const response = await apiFetch(`${BASE_URL}/${id}/permissions`);

    await checkResponse(response, 'load permissions');
    return response.json();
}

export async function getAssignedWarehouses(id: number): Promise<number[]> {
    const response = await apiFetch(`${BASE_URL}/${id}/warehouses`);

    await checkResponse(response, 'load warehouses');
    return response.json();
}

export async function assignWarehouses(id: number, warehouseIds: number[]): Promise<void> {
    const response = await apiFetch(`${BASE_URL}/${id}/warehouses`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ warehouseIds }),
    });

    await checkResponse(response, 'assign warehouses');
}

async function checkResponse(response: Response, action: string) {
    if (response.status === 400) {
        const message = await response.text();
        throw new AccountValidationError(message || 'Please check your input.');
    }
    if (response.status === 404) {
        throw new AccountNotFoundError('Account not found');
    }
    if (!response.ok) {
        throw new Error(`Failed to ${action} (${response.status})`);
    }
}
