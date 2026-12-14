import { useEffect } from 'react';
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { useFetch } from '../hooks/useFetch.js';
export default function Layout() {
  const { user, cartCount, logout } = useAuth(); const { data: categories } = useFetch('/api/catalog/categories'); const navigate = useNavigate(); const { pathname } = useLocation();
  useEffect(() => { window.scrollTo(0, 0); }, [pathname]);
  async function signOut() { await logout(); navigate('/'); }
  return <><header className="navbar"><Link to="/" className="logo">FashionStore</Link><nav className="menu"><NavLink to="/" end>Trang chủ</NavLink>{(categories || []).map((c) => <NavLink key={c.id} to={`/category/${c.id}`}>{c.name}</NavLink>)}</nav><div className="nav-actions"><Link to="/cart" className="cart-link" aria-label="Giỏ hàng">🛍{cartCount > 0 && <span className="cart-badge">{cartCount}</span>}</Link>{user ? <div className="user-box"><span>Xin chào, <b>{user.fullName || user.email}</b></span>{(user.admin || user.staff) && <a className="btn btn-outline" href="/admin/orders">Quản trị</a>}<Link className="btn btn-outline" to="/orders">Đơn hàng</Link><button className="btn btn-outline" onClick={signOut}>Đăng xuất</button></div> : <div><Link className="btn btn-outline" to="/login">Đăng nhập</Link> <Link className="btn" to="/register">Đăng ký</Link></div>}</div></header><Outlet/><footer className="footer">© 2026 FashionStore</footer></>;
}
