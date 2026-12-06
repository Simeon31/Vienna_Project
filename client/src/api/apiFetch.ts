/** Thrown on 403: the user is logged in but not allowed to do this. */
export class ForbiddenError extends Error {}

/** Thrown on 401: the session has expired or the user logged out in another tab. */
export class SessionExpiredError extends Error {}

/** Fired when the backend answers 401, so the app can go back to the login page. */
export const SESSION_EXPIRED_EVENT = 'auth:session-expired';

const METHODS_THAT_CHANGE_DATA = ['POST', 'PUT', 'PATCH', 'DELETE'];

export function readCookie(name: string): string | null {
    const cookie = document.cookie.split('; ').find((entry) => entry.startsWith(`${name}=`));
    return cookie ? decodeURIComponent(cookie.substring(name.length + 1)) : null;
}

/**
 * fetch for our own backend. Sends the CSRF token with every request that changes data,
 * and turns 401 and 403 into clear errors, so no page has to handle them on its own.
 */
export async function apiFetch(url: string, init: RequestInit = {}): Promise<Response> {
    const method = (init.method ?? 'GET').toUpperCase();
    const headers = new Headers(init.headers);

    if (METHODS_THAT_CHANGE_DATA.includes(method)) {
        const token = readCookie('XSRF-TOKEN');
        if (token) {
            headers.set('X-XSRF-TOKEN', token);
        }
    }

    const response = await fetch(url, { ...init, headers });

    if (response.status === 401) {
        window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT));
        throw new SessionExpiredError('Your session has expired. Please log in again.');
    }
    if (response.status === 403) {
        throw new ForbiddenError("You don't have permission to do this.");
    }

    return response;
}