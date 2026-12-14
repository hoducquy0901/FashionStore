import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
export default function ProtectedRoute({ children }) {
  const { user, loading } = useAuth(); const location = useLocation();
  if (loading) return <main className="container"><p className="page-note">Đang tải...</p></main>;
  return user ? children : <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
}
