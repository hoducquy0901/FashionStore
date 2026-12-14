function cookie(name) {
  const found = document.cookie.match(new RegExp(`(?:^|; )${name}=([^;]*)`));
  return found ? decodeURIComponent(found[1]) : null;
}

export class ApiError extends Error {
  constructor(status, data) { super(data?.message || `Lỗi ${status}`); this.status = status; this.data = data || {}; this.fieldErrors = data?.errors || null; }
}

async function request(method, url, body, form = false) {
  const headers = { Accept: 'application/json', 'X-Requested-With': 'XMLHttpRequest' };
  let payload;
  if (body !== undefined) {
    headers['Content-Type'] = form ? 'application/x-www-form-urlencoded' : 'application/json';
    payload = form ? new URLSearchParams(body).toString() : JSON.stringify(body);
  }
  if (method !== 'GET') { const token = cookie('XSRF-TOKEN'); if (token) headers['X-XSRF-TOKEN'] = token; }
  const res = await fetch(url, { method, headers, body: payload, credentials: 'same-origin' });
  if (res.status === 204) return null;
  const text = await res.text(); let data = null;
  if (text) { try { data = JSON.parse(text); } catch { data = { message: text }; } }
  if (!res.ok) throw new ApiError(res.status, data);
  return data;
}

export const api = {
  get: (url) => request('GET', url), post: (url, data) => request('POST', url, data),
  put: (url, data) => request('PUT', url, data), del: (url) => request('DELETE', url),
  postForm: (url, data) => request('POST', url, data, true),
};
