import { Route, Routes } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { Home, ProductDetail, Login, Register, Cart, Checkout, Orders, OrderDetail, PaymentResult, NotFound, ReviewPage } from './pages/Pages.jsx';
const Private = ({ children }) => <ProtectedRoute>{children}</ProtectedRoute>;
export default function App() {
  return <Routes><Route element={<Layout/>}><Route index element={<Home/>}/><Route path="category/:id" element={<Home/>}/><Route path="product/:id" element={<ProductDetail/>}/><Route path="login" element={<Login/>}/><Route path="register" element={<Register/>}/><Route path="cart" element={<Private><Cart/></Private>}/><Route path="checkout" element={<Private><Checkout/></Private>}/><Route path="orders" element={<Private><Orders/></Private>}/><Route path="orders/:code" element={<Private><OrderDetail/></Private>}/><Route path="orders/:code/review" element={<Private><ReviewPage/></Private>}/><Route path="payment/result" element={<PaymentResult/>}/><Route path="*" element={<NotFound/>}/></Route></Routes>;
}
