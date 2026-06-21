import { createContext, useContext, useMemo, useState } from 'react';
import { post } from '../api/client';
const C = createContext(null);
const USER_KEY = 'employee_hub_user', TOKEN_KEY = 'employee_hub_token';
export function AuthProvider({ children }) {
    const [user, setState] = useState(() => { try {
        return JSON.parse(localStorage.getItem(USER_KEY) || 'null');
    }
    catch {
        return null;
    } });
    const value = useMemo(() => ({ user, async login(identifier, password) { const r = await post('/api/auth/login', { identifier, password }); localStorage.setItem(TOKEN_KEY, r.token); localStorage.setItem(USER_KEY, JSON.stringify(r.user)); setState(r.user); return r.user; }, logout() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); setState(null); }, setUser(u) { localStorage.setItem(USER_KEY, JSON.stringify(u)); setState(u); } }), [user]);
    return <C.Provider value={value}>{children}</C.Provider>;
}
export function useAuth() { const c = useContext(C); if (!c)
    throw new Error('AuthProvider missing'); return c; }
