import { createContext } from 'react';
import type { CurrentUser } from './types';

export interface AuthState {
    user: CurrentUser | null;
    /** True until we know whether someone is logged in. */
    loading: boolean;
    login: (username: string, password: string) => Promise<void>;
    logout: () => Promise<void>;
}

export const AuthContext = createContext<AuthState | null>(null);