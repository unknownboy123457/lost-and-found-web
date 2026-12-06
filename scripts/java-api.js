// Minimal browser-to-Java API bridge
const JavaApi = {
  async request(path, method = 'GET', body = null) {
    const opts = {
      method,
      headers: { 'Content-Type': 'application/json' }
    };
    if (body !== null) {
      opts.body = JSON.stringify(body);
    }
    const res = await fetch(path, opts);
    return await res.json();
  },

  login(username, password) {
    return this.request('/api/auth/login', 'POST', { username, password });
  },

  register(data) {
    return this.request('/api/auth/register', 'POST', data);
  },

  getItems(params = {}) {
    const q = new URLSearchParams(params).toString();
    return this.request('/api/items' + (q ? '?' + q : ''));
  },

  getItem(id) {
    return this.request('/api/items/view?id=' + encodeURIComponent(id));
  },

  reportItem(data) {
    return this.request('/api/items', 'POST', data);
  },

  getCategories(onlyActive = true) {
    return this.request('/api/categories?active=' + (onlyActive ? 'true' : 'false'));
  },

  saveCategory(data) {
    return this.request('/api/categories', 'POST', data);
  },

  getClaims() {
    return this.request('/api/claims');
  },

  submitClaim(data) {
    return this.request('/api/claims', 'POST', data);
  },

  updateClaimStatus(id, status, admin_notes = '') {
    return this.request('/api/claims/status', 'POST', { id, status, admin_notes });
  },

  submitInquiry(data) {
    return this.request('/api/inquiries', 'POST', data);
  },

  getAdminStats() {
    return this.request('/api/admin/stats');
  },

  getAdminUsers() {
    return this.request('/api/admin/users');
  }
};

if (typeof window !== 'undefined') {
  window.JavaApi = JavaApi;
}
