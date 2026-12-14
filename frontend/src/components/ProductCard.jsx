import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';
import { useToast } from '../context/ToastContext.jsx';
import { money } from '../utils/format.js';
export default function ProductCard({ product }) {
  const { user, setCartCount } = useAuth(); const { notify } = useToast(); const navigate = useNavigate(); const location = useLocation(); const [busy, setBusy] = useState(false);
  async function add(buyNow) {
    if (!user) return navigate('/login', { state: { from: location.pathname } });
    setBusy(true);
    try { const result = await api.post('/api/cart/items', { productId: product.id, quantity: 1 }); setCartCount(result.count); buyNow ? navigate('/checkout') : notify('Đã thêm sản phẩm vào giỏ hàng'); }
    catch (e) { if (e.data.code === 'NEED_VARIANT') navigate(`/product/${product.id}`); else notify(e.message, 'err'); }
    finally { setBusy(false); }
  }
  return <article className="product-card"><Link className="product-img" to={`/product/${product.id}`}>{product.imageUrl ? <img src={product.imageUrl} alt={product.name}/> : <span className="no-img">Chưa có ảnh</span>}</Link><div className="product-info"><h3><Link to={`/product/${product.id}`}>{product.name}</Link></h3><p className="brand">{product.brand}</p><p className="price">{money(product.price)}</p><div className="card-actions"><button className="btn btn-outline btn-sm" disabled={busy} onClick={() => add(false)}>Thêm vào giỏ</button><button className="btn btn-sm" disabled={busy} onClick={() => add(true)}>Mua ngay</button></div></div></article>;
}
