import type { CurrentUser } from '../types';
import { apiFetch, readCookie } from '../../../api/apiFetch';

export class InvalidCredentialsError extends Error {}

export async function login(username: string, password: string): Promise<CurrentUser> {
    // Get a fresh CSRF token first; after a logout the old cookie is gone
    await fetch('/api/auth/csrf');

    const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': readCookie('XSRF-TOKEN') ?? '',
        },
        body: JSON.stringify({ username, password }),
    });

    if (response.status === 401) {
        throw new InvalidCredentialsError('Invalid username or password.');
    }
    if (!response.ok) {
        throw new Error(`Login failed (${response.status})`);
    }

    return response.json();
}

/** The logged-in user, or null if nobody is logged in. */
export async function getCurrentUser(): Promise<CurrentUser | null> {
    const response = await fetch('/api/auth/me');

    if (response.status === 401) {
        return null;
    }
    if (!response.ok) {
        throw new Error(`Failed to load the current user (${response.status})`);
    }

    return response.json();
}

export async function logout(): Promise<void> {
    const response = await apiFetch('/api/auth/logout', { method: 'POST' });

    if (!response.ok) {
        throw new Error(`Logout failed (${response.status})`);
    }
}