import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api } from '../api/client.js';

const Context = createContext(null);
export const useAuth = () => useContext(Context);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null); const [cartCount, setCartCount] = useState(0); const [loading, setLoading] = useState(true);
  const refresh = useCallback(async () => {
    try { const me = await api.get('/api/auth/me'); setUser(me.authenticated ? me : null); setCartCount(me.cartCount || 0); }
    catch { setUser(null); setCartCount(0); } finally { setLoading(false); }
  }, []);
  useEffect(() => { refresh(); }, [refresh]);
  const login = async (email, password) => { await api.postForm('/api/auth/login', { email, password }); await refresh(); };
  const logout = async () => { await api.post('/api/auth/logout'); await refresh(); };
  return <Context.Provider value={{ user, cartCount, setCartCount, loading, refresh, login, logout }}>{children}</Context.Provider>;
}
