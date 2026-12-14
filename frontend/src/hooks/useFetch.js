import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client.js';
export function useFetch(url) {
  const [state, setState] = useState({ data: null, error: null, loading: true }); const [tick, setTick] = useState(0);
  useEffect(() => { let active = true; setState((s) => ({ ...s, loading: true, error: null })); api.get(url).then((data) => { if (active) setState({ data, error: null, loading: false }); }).catch((error) => { if (active) setState({ data: null, error, loading: false }); }); return () => { active = false; }; }, [url, tick]);
  const reload = useCallback(() => setTick((n) => n + 1), []); const setData = useCallback((data) => setState({ data, error: null, loading: false }), []);
  return { ...state, reload, setData };
}
