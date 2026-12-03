import { useEffect, useState, type ReactNode } from 'react';
import { AuthContext } from './AuthContext';
import * as authApi from './api/authApi';
import type { CurrentUser } from './types';

/** Knows who is logged in and offers login and logout to the whole app. */
export default function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<CurrentUser | null>(null);
    const [loading, setLoading] = useState(true);

    // On start, ask the backend whether the browser still has a valid session
    useEffect(() => {
        let ignore = false;

        authApi
            .getCurrentUser()
            .then((current) => {
                if (!ignore) setUser(current);
            })
            .catch((caught) => console.error('Checking the login failed:', caught))
            .finally(() => {
                if (!ignore) setLoading(false);
            });

        return () => {
            ignore = true;
        };
    }, []);

    const login = async (username: string, password: string) => {
        setUser(await authApi.login(username, password));
    };

    const logout = async () => {
        try {
            await authApi.logout();
        } finally {
            // Even if the request fails, the app should no longer act as logged in
            setUser(null);
        }
    };

    return <AuthContext.Provider value={{ user, loading, login, logout }}>{children}</AuthContext.Provider>;
}