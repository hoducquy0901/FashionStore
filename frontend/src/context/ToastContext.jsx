import { createContext, useCallback, useContext, useRef, useState } from 'react';
const Context = createContext(null);
export const useToast = () => useContext(Context);
export function ToastProvider({ children }) {
  const [toast, setToast] = useState(null); const timer = useRef();
  const notify = useCallback((message, type = 'ok') => { clearTimeout(timer.current); setToast({ message, type }); timer.current = setTimeout(() => setToast(null), 4000); }, []);
  return <Context.Provider value={{ notify }}>{children}{toast && <div className={`toast flash-${toast.type}`} role="status">{toast.message}</div>}</Context.Provider>;
}
