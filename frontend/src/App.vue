<script setup>
import { computed, onMounted, ref } from 'vue';

const data = window.__PAGE_DATA__ || {};
const path = window.location.pathname;
const csrf = data._csrf || {};
const csrfName = csrf.parameterName || '_csrf';
const csrfToken = csrf.token || '';
const catalog = ref(null);
const catalogError = ref('');
const selectedColor = ref('');
const selectedSize = ref('');
const importRows = ref([]);
const importVariantId = ref('');
const importQuantity = ref(1);
const importUnitCost = ref(0);
const categoryId = Number(data.activeCategoryId || path.match(/^\/category\/(\d+)/)?.[1] || 0) || null;
const route = computed(() => {
  if (data.vuePageKind === 'upload-error') return 'upload-error';
  if (path === '/' || path.startsWith('/category/')) return 'catalog';
  if (path.startsWith('/product/')) return 'product';
  if (path === '/login') return 'login';
  if (path === '/register') return 'register';
  if (path === '/cart') return 'cart';
  if (path === '/checkout') return 'checkout';
  if (path === '/orders') return 'orders';
  if (/^\/orders\//.test(path)) return 'order-detail';
  if (path.startsWith('/payment/vnpay/return')) return 'payment-result';
  if (path === '/admin/products/new' || /^\/admin\/products\/\d+$/.test(path)) return 'admin-product-form';
  if (path === '/admin/products') return 'admin-products';
  if (/^\/admin\/orders\/[^/]+$/.test(path)) return 'admin-order-detail';
  if (path === '/admin/orders') return 'admin-orders';
  if (path === '/admin/packing') return 'admin-packing';
  if (path === '/admin/handover') return 'admin-handover';
  if (/^\/admin\/inventory\/\d+\/history$/.test(path)) return 'admin-inventory-history';
  if (path === '/admin/inventory') return 'admin-inventory';
  if (path === '/admin/imports/new') return 'admin-import-form';
  if (/^\/admin\/imports\/[^/]+$/.test(path)) return 'admin-import-detail';
  if (path === '/admin/imports') return 'admin-imports';
  if (path === '/admin/attributes') return 'admin-attributes';
  return 'not-found';
});

const title = computed(() => ({
  catalog: catalog.value?.title || data.title || 'Sản phẩm mới nhất',
  product: data.product?.productName || 'Chi tiết sản phẩm',
  login: 'Đăng nhập', register: 'Đăng ký', cart: 'Giỏ hàng', checkout: 'Thanh toán',
  orders: 'Đơn hàng của tôi', 'order-detail': `Đơn hàng ${data.order?.orderCode || ''}`,
  'payment-result': 'Kết quả thanh toán', 'admin-products': 'Quản lý sản phẩm',
  'admin-product-form': data.form?.productId ? 'Chỉnh sửa sản phẩm' : 'Thêm sản phẩm',
  'admin-orders': 'Quản lý đơn hàng', 'admin-order-detail': 'Chi tiết đơn hàng',
  'admin-packing': 'Đóng hàng', 'admin-handover': 'Bàn giao đơn hàng',
  'admin-inventory': 'Tồn kho', 'admin-inventory-history': 'Lịch sử xuất nhập kho',
  'admin-imports': 'Phiếu nhập hàng', 'admin-import-form': 'Tạo phiếu nhập',
  'admin-import-detail': 'Chi tiết phiếu nhập', 'admin-attributes': 'Quản lý thuộc tính',
}[route.value] || 'FashionStore'));

const categories = computed(() => catalog.value?.categories || data.categories || []);
const username = computed(() => catalog.value?.username || data.username || null);
const isAdmin = computed(() => catalog.value?.admin ?? data.isAdmin ?? false);
const cartCount = computed(() => catalog.value?.cartCount ?? data.cartCount ?? 0);
const product = computed(() => data.product || {});
const selectedVariant = computed(() => (data.variants || []).find((variant) =>
  String(variant.color?.colorId || '') === String(selectedColor.value)
  && String(variant.size?.sizeId || '') === String(selectedSize.value)));
const items = computed(() => data.items || []);
const orderList = computed(() => data.orders || []);
const csrfReady = computed(() => Boolean(csrfToken));
const paymentError = computed(() => new URLSearchParams(window.location.search).has('error'));
const logoutSuccess = computed(() => new URLSearchParams(window.location.search).has('logout'));

function money(value) {
  const number = Number(value || 0);
  return new Intl.NumberFormat('vi-VN').format(number) + ' ₫';
}
function valueOf(object, ...keys) {
  if (!object) return '';
  for (const key of keys) if (object[key] !== undefined && object[key] !== null) return object[key];
  return '';
}
function rowsFor(key) {
  const value = data[key];
  if (Array.isArray(value)) return value;
  if (Array.isArray(value?.content)) return value.content;
  return [];
}
function display(value) {
  if (value == null) return '—';
  if (typeof value === 'object') return value.name || value.label || value.categoryName || value.productName || value.orderCode || '';
  return String(value);
}
function pretty(key) {
  return key.replace(/([A-Z])/g, ' $1').replace(/^./, (letter) => letter.toUpperCase());
}
function objectEntries(row) {
  return Object.entries(row || {}).filter(([key, value]) => !key.toLowerCase().includes('password')
    && !key.toLowerCase().includes('token') && value !== null && typeof value !== 'object');
}
function orderCodeFromPath() { return decodeURIComponent(path.split('/').filter(Boolean).at(-1) || ''); }
function formPage(pathname) { return `${pathname}${window.location.search}`; }
function addImportLine() {
  if (!importVariantId.value) return;
  importRows.value.push({ variantId: importVariantId.value, quantity: importQuantity.value, unitCost: importUnitCost.value });
}
function removeImportLine(index) { importRows.value.splice(index, 1); }

async function loadCatalog() {
  const query = categoryId ? `?categoryId=${categoryId}` : '';
  try {
    const response = await fetch(`/api/catalog/home${query}`, { credentials: 'same-origin' });
    if (!response.ok) throw new Error('Không thể tải sản phẩm.');
    catalog.value = await response.json();
  } catch (error) {
    catalogError.value = error.message || 'Không thể tải dữ liệu.';
  }
}
onMounted(() => { if (route.value === 'catalog') loadCatalog(); });
</script>

<template>
  <header class="navbar">
    <a href="/" class="logo">FashionStore</a>
    <nav class="menu" v-if="route !== 'login' && route !== 'register'" aria-label="Danh mục">
      <a href="/" :class="{ active: route === 'catalog' && !categoryId }">Tất cả</a>
      <a v-for="category in categories" :key="valueOf(category, 'categoryId', 'id')"
         :href="`/category/${valueOf(category, 'categoryId', 'id')}`"
         :class="{ active: Number(data.activeCategoryId) === Number(valueOf(category, 'categoryId', 'id')) }">
        {{ valueOf(category, 'categoryName', 'name') }}
      </a>
    </nav>
    <div class="auth" v-if="route !== 'login' && route !== 'register'">
      <a href="/cart" class="cart-link" aria-label="Giỏ hàng">
        <svg class="cart-icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 4h2l2.2 10.2a2 2 0 0 0 2 1.6h8.6a2 2 0 0 0 1.9-1.4L22 8H6"/><circle cx="10" cy="20" r="1"/><circle cx="18" cy="20" r="1"/></svg>
        <span>Giỏ hàng</span><span class="cart-badge" v-if="cartCount">{{ cartCount }}</span>
      </a>
      <template v-if="username">
        <span>Xin chào, <b>{{ username }}</b></span>
        <a v-if="isAdmin" href="/admin/orders" class="btn btn-outline">Quản trị</a>
        <a href="/orders" class="btn btn-outline">Đơn hàng</a>
        <form action="/logout" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-outline">Đăng xuất</button></form>
      </template>
      <template v-else><a href="/login" class="btn btn-outline">Đăng nhập</a><a href="/register" class="btn">Đăng ký</a></template>
    </div>
  </header>

  <div v-if="data.cartMessage" class="flash flash-ok">{{ data.cartMessage }}</div>
  <div v-if="data.cartError || data.orderError || data.adminError" class="flash flash-err">
    {{ data.cartError || data.orderError || data.adminError }}
  </div>
  <div v-if="data.validationErrors?.length" class="flash flash-err" role="alert">
    <p v-for="(error,index) in data.validationErrors" :key="`${error.field}-${index}`">{{ error.field }}: {{ error.message }}</p>
  </div>
  <div v-if="data.adminMessage" class="flash flash-ok">{{ data.adminMessage }}</div>

  <section v-if="route === 'upload-error'" class="container page-content">
    <div class="box upload-error"><h1>Ảnh tải lên vượt quá dung lượng cho phép</h1><p>Hãy chọn ảnh nhỏ hơn giới hạn của hệ thống rồi thử lại.</p><a href="javascript:history.back()" class="btn">Quay lại</a></div>
  </section>

  <section v-else-if="route === 'catalog'" class="page-view">
    <section class="banner"><h1>Phong cách của bạn, cá tính của bạn</h1><p>Khám phá bộ sưu tập thời trang mới nhất</p></section>
    <main class="container">
      <h2 class="section-title">{{ title }}</h2>
      <p v-if="catalogError" class="flash flash-err">{{ catalogError }}</p>
      <p v-else-if="!catalog" class="empty">Đang tải sản phẩm...</p>
      <p v-else-if="!catalog.products.length" class="empty">Chưa có sản phẩm nào.</p>
      <div v-else class="product-grid">
        <article class="product-card" v-for="item in catalog.products" :key="item.id">
          <a class="product-img" :href="`/product/${item.id}`"><img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.name"><span v-else class="no-img">Chưa có ảnh</span></a>
          <div class="product-info"><h3><a :href="`/product/${item.id}`">{{ item.name }}</a></h3><p class="brand">{{ item.brand }}</p><p class="price">{{ money(item.price) }}</p>
            <div class="card-actions"><form action="/cart/add" method="post"><input type="hidden" :name="catalog.csrfParameter" :value="catalog.csrfToken"><input type="hidden" name="productId" :value="item.id"><button class="btn btn-outline btn-sm">Thêm vào giỏ</button></form>
              <form action="/cart/add" method="post"><input type="hidden" :name="catalog.csrfParameter" :value="catalog.csrfToken"><input type="hidden" name="productId" :value="item.id"><input type="hidden" name="buyNow" value="true"><button class="btn btn-sm">Mua ngay</button></form></div>
          </div>
        </article>
      </div>
    </main>
  </section>

  <main v-else class="container page-content">
    <h1 class="section-title">{{ title }}</h1>

    <section v-if="route === 'login' || route === 'register'" class="auth-card">
      <p v-if="paymentError" class="flash flash-err">Email hoặc mật khẩu không đúng.</p>
      <p v-if="logoutSuccess" class="flash flash-ok">Bạn đã đăng xuất.</p>
      <p v-if="data.authError || data.errorMessage" class="flash flash-err">{{ data.authError || data.errorMessage }}</p>
      <form :action="route === 'login' ? '/login' : '/register'" method="post">
        <input type="hidden" :name="csrfName" :value="csrfToken">
        <template v-if="route === 'register'">
          <label>Họ và tên<input name="fullname" autocomplete="name" :value="data.registerRequest?.fullname || ''" required></label>
          <label>Số điện thoại<input name="phone" autocomplete="tel" :value="data.registerRequest?.phone || ''" required></label>
        </template>
        <label>Email<input name="email" type="email" autocomplete="email" :value="route === 'register' ? (data.registerRequest?.email || '') : ''" required></label>
        <label>Mật khẩu<input name="password" type="password" :autocomplete="route === 'login' ? 'current-password' : 'new-password'" required></label>
        <label v-if="route === 'register'">Xác nhận mật khẩu<input name="confirmPassword" type="password" autocomplete="new-password" required></label>
        <button class="btn btn-block" type="submit">{{ route === 'login' ? 'Đăng nhập' : 'Tạo tài khoản' }}</button>
      </form>
      <p class="form-hint"><a :href="route === 'login' ? '/register' : '/login'">{{ route === 'login' ? 'Chưa có tài khoản? Đăng ký' : 'Đã có tài khoản? Đăng nhập' }}</a></p>
    </section>

    <section v-else-if="route === 'product'" class="detail page-data-grid">
      <div class="detail-gallery"><img class="detail-main-image" :src="data.mainImage || product.mainImageUrl || ''" :alt="product.productName">
        <div class="thumbs"><img v-for="image in (data.productImages || data.images || [])" :key="image.imageId" :src="image.imageUrl" :alt="product.productName"></div></div>
      <div class="detail-info"><h2>{{ product.productName }}</h2><p class="brand">{{ product.brand }}</p><p class="price big">{{ money(data.minPrice || product.basePrice) }}</p><p>{{ product.description }}</p>
        <form action="/cart/add" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="productId" :value="product.productId">
          <input type="hidden" name="variantId" :value="selectedVariant?.variantId">
          <label>Màu sắc<select v-model="selectedColor"><option value="">Chọn màu</option><option v-for="color in data.colors || []" :key="color.colorId" :value="String(color.colorId)">{{ color.colorName }}</option></select></label>
          <label>Kích cỡ<select v-model="selectedSize"><option value="">Chọn kích cỡ</option><option v-for="size in data.sizes || []" :key="size.sizeId" :value="String(size.sizeId)">{{ size.sizeName }}</option></select></label>
          <label>Số lượng<input type="number" name="quantity" value="1" min="1" max="99"></label>
          <p v-if="!(data.variants || []).length" class="empty">Sản phẩm tạm thời hết hàng.</p>
          <p v-else-if="!selectedVariant" class="hint">Chọn màu sắc và kích cỡ để tiếp tục.</p>
          <div class="form-actions" v-else><button class="btn btn-outline" name="buyNow" value="false">Thêm vào giỏ</button><button class="btn" name="buyNow" value="true">Mua ngay</button></div>
        </form>
      </div>
    </section>

    <section v-else-if="route === 'cart'" class="box">
      <p v-if="!items.length" class="empty">Giỏ hàng của bạn đang trống.</p>
      <div v-for="item in items" :key="item.cartItemId" class="data-row">
        <div><b>{{ item.variant?.product?.productName }}</b><p>{{ item.variant?.color?.colorName }} / {{ item.variant?.size?.sizeName }}</p></div>
        <form action="/cart/update" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="cartItemId" :value="item.cartItemId"><input type="number" name="quantity" :value="item.quantity" min="1" max="99"><button class="btn btn-outline">Cập nhật</button></form>
        <form action="/cart/remove" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="cartItemId" :value="item.cartItemId"><button class="btn btn-danger">Xóa</button></form>
        <b>{{ money(item.lineTotal) }}</b>
      </div>
      <div v-if="items.length" class="form-actions"><strong>Tạm tính: {{ money(data.total) }}</strong><a class="btn" href="/checkout">Tiến hành đặt hàng</a></div>
    </section>

    <section v-else-if="route === 'checkout'" class="checkout">
      <form action="/checkout" method="post" class="checkout-columns"><input type="hidden" :name="csrfName" :value="csrfToken">
        <div class="box"><h2>Địa chỉ nhận hàng</h2>
          <label v-for="address in data.addresses || []" :key="address.addressId" class="radio-row"><input type="radio" name="addressId" :value="address.addressId"><span><b>{{ address.receiverName }}</b> · {{ address.phone }}<br>{{ address.addressDetail }}, {{ address.ward }}, {{ address.district }}, {{ address.province }}</span></label>
          <label class="radio-row"><input type="radio" name="addressId" value=""><b>Dùng địa chỉ mới</b></label>
          <label>Họ tên người nhận<input name="receiverName" :value="data.profileName"></label><label>Số điện thoại<input name="phone" :value="data.profilePhone"></label>
          <label>Tỉnh / Thành phố<input name="province"></label><label>Quận / Huyện<input name="district"></label><label>Phường / Xã<input name="ward"></label><label>Địa chỉ chi tiết<input name="addressDetail"></label>
          <h2>Phương thức thanh toán</h2><label class="radio-row"><input type="radio" name="paymentMethod" value="COD" checked>Thanh toán khi nhận hàng (COD)</label><label class="radio-row"><input type="radio" name="paymentMethod" value="BANK_TRANSFER">Chuyển khoản ngân hàng</label><label class="radio-row"><input type="radio" name="paymentMethod" value="E_WALLET">Thanh toán online qua VNPay</label>
          <label>Ghi chú<textarea name="note" rows="3" maxlength="200"></textarea></label>
        </div>
        <aside class="box"><h2>Đơn hàng của bạn</h2><div v-for="item in items" :key="item.cartItemId" class="sum-row"><span>{{ item.variant?.product?.productName }} × {{ item.quantity }}</span><b>{{ money(item.lineTotal) }}</b></div>
          <div class="sum-row"><span>Tạm tính</span><b>{{ money(data.total) }}</b></div><div class="sum-row"><span>Phí vận chuyển</span><b>{{ money(data.shippingFee) }}</b></div><div class="sum-row sum-total"><span>Tổng cộng</span><b>{{ money(data.finalAmount) }}</b></div><button class="btn btn-block">Đặt hàng</button><a href="/cart">Quay lại giỏ hàng</a></aside>
      </form>
    </section>

    <section v-else-if="route === 'orders'" class="box">
      <p v-if="!orderList.length" class="empty">Bạn chưa có đơn hàng nào.</p>
      <div v-for="order in orderList" :key="order.orderCode" class="data-row"><a :href="`/orders/${order.orderCode}`"><b>{{ order.orderCode }}</b></a><span>{{ order.orderStatus }}</span><span>{{ money(order.totalAmount || order.total) }}</span></div>
    </section>

    <section v-else-if="route === 'order-detail'" class="box">
      <p>Mã đơn: <b>{{ data.order?.orderCode }}</b></p><p>Trạng thái: {{ data.order?.orderStatus }}</p><p>Thanh toán: {{ data.payment?.paymentStatus }} · {{ data.payment?.paymentMethod }}</p>
      <div v-for="detail in data.details || []" :key="detail.orderDetailId" class="data-row"><span>{{ detail.productName || detail.variant?.product?.productName }} × {{ detail.quantity }}</span><b>{{ money(detail.lineTotal || detail.subtotal) }}</b></div>
      <p v-if="data.bankName">Chuyển khoản: {{ data.bankName }} · {{ data.bankAccount }} · {{ data.bankOwner }}</p>
      <form v-if="data.order?.orderStatus === 'PENDING'" :action="`/orders/${data.order.orderCode}/cancel`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Hủy đơn</button></form>
      <a v-if="data.order?.paymentMethod === 'E_WALLET' && data.payment?.paymentStatus !== 'SUCCESS'" :href="`/payment/vnpay/pay/${data.order.orderCode}`" class="btn">Thanh toán lại qua VNPay</a>
    </section>

    <section v-else-if="route === 'payment-result'" class="box"><h2>{{ data.status }}</h2><p>{{ data.message }}</p><p v-if="data.orderCode">Mã đơn: {{ data.orderCode }}</p><p v-if="data.amount">Số tiền: {{ money(data.amount) }}</p><a href="/orders" class="btn">Đơn hàng của tôi</a><a href="/" class="btn btn-outline">Tiếp tục mua sắm</a></section>

    <section v-else-if="route.startsWith('admin-')" class="admin-area">
      <nav class="admin-links"><a href="/admin/orders">Đơn hàng</a><a href="/admin/packing">Đóng hàng</a><a href="/admin/handover">Bàn giao</a><a href="/admin/products">Sản phẩm</a><a href="/admin/imports">Nhập hàng</a><a href="/admin/inventory">Tồn kho</a><a href="/admin/attributes">Thuộc tính</a></nav>

      <section v-if="route === 'admin-products'" class="box"><div class="form-actions"><a href="/admin/products/new" class="btn">Thêm sản phẩm</a></div><form action="/admin/products" method="get" class="search-form"><input name="keyword" :value="data.keyword" placeholder="Tìm tên hoặc thương hiệu"><select name="status"><option value="">Tất cả trạng thái</option><option value="ACTIVE">Đang bán</option><option value="INACTIVE">Ngừng bán</option><option value="DRAFT">Bản nháp</option></select><button class="btn">Lọc</button></form><div v-for="row in rowsFor('products')" :key="row.productId" class="data-row"><a :href="`/admin/products/${row.productId}`"><b>{{ row.productName }}</b></a><span>{{ row.brand }}</span><span>{{ money(row.basePrice) }}</span><span>{{ row.status }}</span></div></section>

      <section v-else-if="route === 'admin-product-form'" class="box">
        <form action="/admin/products/save" method="post" class="admin-form-grid"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="productId" :value="data.form?.productId"><label>Tên sản phẩm<input name="productName" :value="data.form?.productName" maxlength="200" required></label><label>Danh mục<select name="categoryId" :value="data.form?.categoryId" required><option value="">Chọn danh mục</option><option v-for="row in data.categoryOptions || []" :key="row.id" :value="row.id">{{ row.label }}</option></select></label><label>Thương hiệu<input name="brand" :value="data.form?.brand" maxlength="100"></label><label>Giá cơ bản<input name="basePrice" type="number" min="0" step="1000" :value="data.form?.basePrice" required></label><label>Trạng thái<select name="status" :value="data.form?.status"><option v-for="(label,key) in data.productStatuses || { ACTIVE:'Đang bán', INACTIVE:'Ngừng bán' }" :key="key" :value="key">{{ label }}</option></select></label><label class="wide-field">Mô tả<textarea name="description" rows="4">{{ data.form?.description }}</textarea></label><button class="btn">Lưu sản phẩm</button></form>
        <template v-if="data.form?.productId">
          <h2>Thêm biến thể</h2><form :action="`/admin/products/${data.form.productId}/variants`" method="post" class="admin-form-grid"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Kích cỡ<select name="sizeId" required><option value="">Chọn size</option><option v-for="size in data.sizes || []" :key="size.id" :value="size.id">{{ size.label }}</option></select></label><label>Màu sắc<select name="colorId" required><option value="">Chọn màu</option><option v-for="color in data.colors || []" :key="color.id" :value="color.id">{{ color.label }}</option></select></label><label>SKU<input name="sku" maxlength="50" required></label><label>Giá biến thể<input type="number" name="price" min="0" step="1000" required></label><label>Trạng thái<select name="status"><option value="ACTIVE">Đang bán</option><option value="INACTIVE">Ngừng bán</option></select></label><button class="btn">Thêm biến thể</button></form>
          <h2>Biến thể hiện có</h2><div v-for="variant in data.variants || []" :key="variant.variantId" class="data-row"><form :action="`/admin/products/${data.form.productId}/variants/${variant.variantId}`" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><select name="sizeId"><option v-for="size in data.sizes || []" :key="size.id" :value="size.id" :selected="size.id === variant.sizeId">{{ size.label }}</option></select><select name="colorId"><option v-for="color in data.colors || []" :key="color.id" :value="color.id" :selected="color.id === variant.colorId">{{ color.label }}</option></select><input name="sku" :value="variant.sku" required><input name="price" type="number" min="0" :value="variant.price" required><select name="status" :value="variant.status"><option value="ACTIVE">Đang bán</option><option value="INACTIVE">Ngừng bán</option></select><button class="btn btn-outline">Lưu</button></form><form v-if="variant.status === 'ACTIVE'" :action="`/admin/products/${data.form.productId}/variants/${variant.variantId}/deactivate`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Ngừng bán</button></form></div>
          <h2>Hình ảnh sản phẩm</h2><form :action="`/admin/products/${data.form.productId}/images`" method="post" enctype="multipart/form-data" class="admin-form-grid"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Chọn ảnh<input type="file" name="file" accept="image/jpeg,image/png,image/gif,image/webp" required></label><label>Biến thể<select name="variantId"><option value="">Ảnh dùng chung</option><option v-for="variant in data.variants || []" :key="variant.variantId" :value="variant.variantId">{{ variant.colorName }} / {{ variant.sizeName }} ({{ variant.sku }})</option></select></label><label><input type="checkbox" name="main" value="true"> Ảnh đại diện</label><button class="btn">Tải ảnh lên</button></form><div class="product-image-grid"><article v-for="image in data.images || []" :key="image.imageId" class="box"><img :src="image.imageUrl" :alt="data.form.productName" class="admin-image"><p>{{ image.variantLabel }} <b v-if="image.main">Ảnh đại diện</b></p><form v-if="!image.main" :action="`/admin/products/${data.form.productId}/images/${image.imageId}/main`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-outline">Chọn ảnh đại diện</button></form><form :action="`/admin/products/${data.form.productId}/images/${image.imageId}/delete`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Xóa ảnh</button></form></article></div>
        </template>
      </section>

      <section v-else-if="route === 'admin-orders'" class="box"><div v-for="row in rowsFor('orders')" :key="row.orderCode" class="data-row"><a :href="`/admin/orders/${row.orderCode}`"><b>{{ row.orderCode }}</b></a><span>{{ row.customerName || row.userName }}</span><span>{{ row.orderStatus }}</span><span>{{ money(row.totalAmount || row.total) }}</span></div></section>

      <section v-else-if="route === 'admin-order-detail'" class="box"><p>Đơn <b>{{ data.order?.orderCode }}</b> · {{ data.customer?.fullName || data.customer?.email }}</p><p>Trạng thái: {{ data.order?.orderStatus }} · Thanh toán: {{ data.payment?.paymentStatus }}</p><form :action="`/admin/orders/${orderCodeFromPath()}/status`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Trạng thái mới<select name="status"><option v-for="status in data.nextStatuses || []" :key="status" :value="status">{{ status }}</option></select></label><button class="btn">Cập nhật trạng thái</button></form><form :action="`/admin/orders/${orderCodeFromPath()}/mark-paid`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-outline">Xác nhận đã thanh toán</button></form><form :action="`/admin/orders/${orderCodeFromPath()}/refund`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Ghi nhận hoàn tiền</button></form></section>

      <section v-else-if="route === 'admin-packing'" class="box"><form action="/admin/packing/scan" method="post" class="search-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input name="sku" placeholder="Quét hoặc nhập mã SKU" required autofocus><button class="btn">Xác nhận mã</button></form><p v-if="!(data.packingOrders || []).length" class="empty">Không có đơn hàng chờ đóng.</p><details v-for="entry in data.packingOrders || []" :key="entry.order?.orderCode" class="admin-record"><summary>{{ entry.order?.orderCode }} · {{ entry.payment?.paymentMethod }} · {{ entry.queueAtText }}</summary><p>Tổng tiền: {{ money(entry.order?.finalAmount) }}</p><div v-for="line in entry.lines || []" :key="line.sku" class="data-row"><span>{{ line.productName }}</span><span>{{ line.sku }} · {{ line.options }}</span><b>{{ line.scannedQuantity }} / {{ line.targetQuantity }}</b></div><form :action="`/admin/packing/orders/${entry.order?.orderCode}/skip`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-outline">Bỏ qua, báo lỗi nghiệp vụ</button></form></details></section>

      <section v-else-if="route === 'admin-handover'" class="box"><div class="handover-current-heading"><h2>Đợt {{ data.handoverPage?.activeBatchCode }}</h2><span>{{ data.handoverPage?.activeBatchCount }} / {{ data.handoverPage?.batchLimit }} đơn</span></div><form action="/admin/handover/scan" method="post" class="search-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input name="orderCode" placeholder="Quét hoặc nhập mã đơn hàng" :disabled="data.handoverPage?.batchFull" required><button class="btn" :disabled="data.handoverPage?.batchFull">Thêm vào đợt</button></form><form action="/admin/handover/complete" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-outline" :disabled="!data.handoverPage?.activeBatchCount">Hoàn thành bàn giao</button></form><form action="/admin/handover/export" method="get" class="search-form"><label>Ngày bàn giao<input type="date" name="date" :value="data.handoverDate" required></label><button class="btn">Xuất file Excel</button></form><details v-for="batch in data.handoverPage?.batches || []" :key="batch.batchCode" class="admin-record"><summary>{{ batch.batchCode }} · {{ batch.completed ? 'Đã hoàn thành' : 'Đang mở' }} · {{ batch.orders?.length }} đơn</summary><div v-for="order in batch.orders || []" :key="order.orderCode" class="data-row"><a :href="`/admin/orders/${order.orderCode}`">{{ order.orderCode }}</a><span>{{ order.receiverName }} · {{ order.phone }}</span><span>{{ order.items }}</span><b>{{ money(order.amount) }}</b></div></details></section>

      <section v-else-if="route === 'admin-inventory'" class="box"><div class="form-actions"><a href="/admin/imports/new" class="btn">Nhập hàng</a><span>Hết hàng: {{ data.outOfStock }} · Sắp hết: {{ data.lowStock }}</span></div><form action="/admin/inventory" method="get" class="search-form"><input name="keyword" :value="data.keyword" placeholder="Tên sản phẩm hoặc SKU"><label><input type="checkbox" name="lowOnly" value="true" :checked="data.lowOnly"> Chỉ hàng sắp hết / hết hàng</label><button class="btn">Lọc</button></form><div v-for="row in rowsFor('items')" :key="row.inventoryId" class="data-row"><div><b>{{ row.variant?.product?.productName }}</b><small>{{ row.variant?.color?.colorName }} / {{ row.variant?.size?.sizeName }} · {{ row.variant?.sku }}</small></div><span>{{ row.inventoryLocation }}</span><span>Tồn {{ row.quantity }} · Giữ {{ row.reservedQuantity }} · Bán được {{ row.available }}</span><form :action="`/admin/inventory/${row.inventoryId}/adjust`" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="keyword" :value="data.keyword"><input type="hidden" name="lowOnly" :value="data.lowOnly"><input type="hidden" name="page" :value="data.inventoryPage?.number"><input type="number" name="quantity" min="0" :value="row.quantity" required><input name="reason" maxlength="150" placeholder="Lý do kiểm kê" required><button class="btn btn-outline">Điều chỉnh</button></form><a :href="`/admin/inventory/${row.inventoryId}/history`">Lịch sử</a></div></section>

      <section v-else-if="route === 'admin-inventory-history'" class="box"><h2>{{ data.inventory?.variant?.product?.productName }}</h2><p>{{ data.inventory?.variant?.sku }} · Tồn {{ data.inventory?.quantity }} · Giữ chỗ {{ data.inventory?.reservedQuantity }} · Bán được {{ data.inventory?.available }}</p><div v-for="row in data.transactions || []" :key="row.transactionId" class="data-row"><span>{{ row.createAtText }}</span><span>{{ data.txLabels?.[row.transactionType] || row.transactionType }}</span><b>{{ row.signedQuantityText }}</b><span>{{ row.displayNote }}</span><span>{{ data.userNames?.[row.userId] }}</span></div><a href="/admin/inventory" class="btn btn-outline">Quay lại tồn kho</a></section>

      <section v-else-if="route === 'admin-imports'" class="box"><div class="form-actions"><a href="/admin/imports/new" class="btn">Tạo phiếu nhập</a></div><form action="/admin/imports" method="get" class="search-form"><input type="hidden" name="status" :value="data.status"><input name="keyword" :value="data.keyword" placeholder="Mã phiếu nhập"><button class="btn">Tìm</button></form><nav class="admin-links"><a href="/admin/imports">Tất cả</a><a href="/admin/imports?status=DRAFT">Nháp</a><a href="/admin/imports?status=CONFIRMED">Đã nhập</a><a href="/admin/imports?status=CANCELLED">Đã hủy</a></nav><div v-for="row in rowsFor('receipts')" :key="row.receiptCode" class="data-row"><a :href="`/admin/imports/${row.receiptCode}`"><b>{{ row.receiptCode }}</b></a><span>{{ data.creators?.[row.createBy]?.fullName || '—' }}</span><span>{{ row.createAtText }}</span><span>{{ money(row.totalAmount) }}</span><span>{{ row.status }}</span><span>{{ row.confirmAtText }}</span></div></section>

      <section v-else-if="route === 'admin-import-form'" class="box"><form action="/admin/imports" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="formToken" :value="data.formToken"><h2>Chọn biến thể nhập kho</h2><select v-model="importVariantId" size="7"><option v-for="variant in data.variants || []" :key="variant.variantId" :value="String(variant.variantId)">{{ variant.product?.productName }} · {{ variant.color?.colorName }} / {{ variant.size?.sizeName }} · {{ variant.sku }}</option></select><div class="inline-form"><label>Số lượng<input v-model.number="importQuantity" type="number" min="1"></label><label>Đơn giá nhập<input v-model.number="importUnitCost" type="number" min="0" step="1000"></label><button type="button" class="btn btn-outline" @click="addImportLine">Thêm vào phiếu</button></div><div v-for="(row,index) in importRows" :key="index" class="data-row"><input type="hidden" name="variantId" :value="row.variantId"><input type="hidden" name="quantity" :value="row.quantity"><input type="hidden" name="unitCost" :value="row.unitCost"><span>{{ data.variants?.find((variant) => String(variant.variantId) === String(row.variantId))?.sku }}</span><span>{{ row.quantity }} × {{ money(row.unitCost) }}</span><button type="button" class="btn btn-danger" @click="removeImportLine(index)">Xóa</button></div><label>Ghi chú<textarea name="note" maxlength="500"></textarea></label><div class="form-actions"><button class="btn btn-outline" name="action" value="draft">Lưu nháp</button><button class="btn" name="action" value="confirm">Lưu và nhập kho</button><a href="/admin/imports" class="btn btn-outline">Hủy</a></div></form></section>

      <section v-else-if="route === 'admin-import-detail'" class="box"><p>Mã phiếu: <b>{{ data.receipt?.receiptCode }}</b> · Trạng thái: {{ data.receipt?.status }}</p><p>Người tạo: {{ data.creator?.fullName }} · {{ data.receipt?.createAtText }}</p><p>{{ data.receipt?.note }}</p><div v-for="row in data.details || []" :key="row.detailId" class="data-row"><span>{{ row.variant?.product?.productName }} · {{ row.variant?.sku }}</span><span>Số lượng: {{ row.quantity }} · Đơn giá: {{ money(row.unitCost) }}</span><b>{{ money(row.subTotal) }}</b></div><form v-if="data.receipt?.status === 'DRAFT'" :action="`/admin/imports/${orderCodeFromPath()}/confirm`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn">Xác nhận nhập kho</button></form><form v-if="data.receipt?.status === 'DRAFT'" :action="`/admin/imports/${orderCodeFromPath()}/cancel`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Hủy phiếu</button></form><form v-if="data.receipt?.status === 'CONFIRMED'" :action="`/admin/imports/${orderCodeFromPath()}/reverse`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Lý do hoàn tác<input name="reason" maxlength="100" required></label><button class="btn btn-danger">Hoàn tác phiếu nhập</button></form><a href="/admin/imports" class="btn btn-outline">Danh sách phiếu nhập</a></section>

      <section v-else-if="route === 'admin-attributes'" class="attributes-grid">
        <div class="box"><h2>Vị trí tồn kho</h2><form action="/admin/attributes/inventory-location/assign" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Dòng tồn kho<select name="inventoryId" required><option value="">Chọn sản phẩm / SKU</option><option v-for="row in data.inventoryRows || []" :key="row.inventoryId" :value="row.inventoryId">#{{ row.inventoryId }} · {{ row.variant?.product?.productName }} · {{ row.variant?.sku }} · {{ row.inventoryLocation }}</option></select></label><label>Vị trí mới<input name="location" maxlength="50" required></label><button class="btn">Gán vị trí</button></form><div v-for="location in data.inventoryLocations || []" :key="location" class="data-row"><b>{{ location }}</b><form action="/admin/attributes/inventory-location/rename" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="location" :value="location"><input name="newLocation" :value="location" maxlength="50" required><button class="btn btn-outline">Đổi tên</button></form><form action="/admin/attributes/inventory-location/delete" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="location" :value="location"><select name="moveTo" required><option value="">Chuyển sang...</option><option v-for="target in data.inventoryLocations.filter((item) => item !== location)" :key="target" :value="target">{{ target }}</option></select><button class="btn btn-danger" :disabled="data.inventoryLocations.length < 2">Xóa</button></form></div></div>
        <div class="box"><h2>Kích cỡ</h2><form action="/admin/attributes/sizes/save" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input name="name" maxlength="20" placeholder="Thêm kích cỡ" required><button class="btn">Thêm</button></form><div v-for="size in data.sizes || []" :key="size.sizeId" class="data-row"><form action="/admin/attributes/sizes/save" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="id" :value="size.sizeId"><input name="name" :value="size.sizeName" maxlength="20" required><button class="btn btn-outline">Lưu</button></form><form :action="`/admin/attributes/sizes/${size.sizeId}/delete`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Xóa</button></form></div></div>
        <div class="box"><h2>Màu sắc</h2><form action="/admin/attributes/colors/save" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input name="name" maxlength="50" placeholder="Tên màu" required><input name="hex" type="color" value="#000000"><button class="btn">Thêm</button></form><div v-for="color in data.colors || []" :key="color.colorId" class="data-row"><form action="/admin/attributes/colors/save" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="id" :value="color.colorId"><input name="name" :value="color.colorName" maxlength="50" required><input name="hex" type="color" :value="color.colorHex || '#000000'"><button class="btn btn-outline">Lưu</button></form><form :action="`/admin/attributes/colors/${color.colorId}/delete`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Xóa</button></form></div></div>
        <div class="box"><h2>Danh mục</h2><form action="/admin/attributes/categories/save" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><label>Tên danh mục<input name="name" maxlength="100" required></label><label>Danh mục cha<select name="parentId"><option value="">Danh mục gốc</option><option v-for="parent in (data.categories || []).filter((item) => item.parentCategoryId == null)" :key="parent.categoryId" :value="parent.categoryId">{{ parent.categoryName }}</option></select></label><label>Mô tả<input name="description" maxlength="255"></label><button class="btn">Thêm danh mục</button></form><div v-for="category in data.categories || []" :key="category.categoryId" class="data-row"><form action="/admin/attributes/categories/save" method="post" class="inline-form"><input type="hidden" :name="csrfName" :value="csrfToken"><input type="hidden" name="id" :value="category.categoryId"><input name="name" :value="category.categoryName" maxlength="100" required><select name="parentId"><option value="" :selected="category.parentCategoryId == null">Danh mục gốc</option><option v-for="parent in (data.categories || []).filter((item) => item.parentCategoryId == null && item.categoryId !== category.categoryId)" :key="parent.categoryId" :value="parent.categoryId" :selected="parent.categoryId === category.parentCategoryId">{{ parent.categoryName }}</option></select><input name="description" :value="category.description" maxlength="255" placeholder="Mô tả"><select name="status" :value="category.status"><option value="ACTIVE">Đang dùng</option><option value="INACTIVE">Ngừng dùng</option></select><button class="btn btn-outline">Lưu</button></form><form :action="`/admin/attributes/categories/${category.categoryId}/delete`" method="post"><input type="hidden" :name="csrfName" :value="csrfToken"><button class="btn btn-danger">Xóa</button></form></div></div>
      </section>

      <section v-else class="box"><p>Trang quản trị chưa có dữ liệu để hiển thị.</p></section>
    </section>

    <section v-else class="box"><p>Không tìm thấy trang bạn yêu cầu.</p><a href="/" class="btn">Về trang chủ</a></section>
  </main>
  <footer class="footer">© 2026 FashionStore</footer>
</template>
