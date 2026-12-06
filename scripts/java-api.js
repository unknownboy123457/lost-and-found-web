// Browser-to-Java API bridge with automatic Bearer token attachment
const JavaApi = {
  TOKEN_KEY: 'lfis_auth_token',

  getToken() {
    return sessionStorage.getItem(this.TOKEN_KEY);
  },

  setToken(token) {
    if (token) {
      sessionStorage.setItem(this.TOKEN_KEY, token);
    } else {
      sessionStorage.removeItem(this.TOKEN_KEY);
    }
  },

  async request(path, method = 'GET', body = null) {
    const headers = { 'Content-Type': 'application/json' };
    const token = this.getToken();
    if (token) {
      headers['Authorization'] = 'Bearer ' + token;
    }

    const opts = { method, headers };
    if (body !== null) {
      opts.body = JSON.stringify(body);
    }

    try {
      const res = await fetch(path, opts);
      let data = {};
      try {
        data = await res.json();
      } catch (e) {
        data = { status: 'failed', msg: 'Invalid server response' };
      }

      if (res.status === 401) {
        this.setToken(null);
        sessionStorage.removeItem('lfis_user_session');
      }
      return data;
    } catch (err) {
      return { status: 'failed', msg: 'Java server unavailable: ' + err.message };
    }
  },

  login(username, password) {
    return this.request('/api/auth/login', 'POST', { username, password });
  },

  register(data) {
    return this.request('/api/auth/register', 'POST', data);
  },

  logout() {
    return this.request('/api/auth/logout', 'POST', {});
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

  updateItemStatus(id, status) {
    return this.request('/api/items/status', 'POST', { id, status });
  },

  deleteItem(id) {
    return this.request('/api/items/delete', 'POST', { id });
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

  getInquiries() {
    return this.request('/api/inquiries');
  },

  submitInquiry(data) {
    return this.request('/api/inquiries', 'POST', data);
  },

  sendOtp(mobile) {
    return this.request('/api/otp/send', 'POST', { mobile });
  },

  verifyOtp(mobile, otp) {
    return this.request('/api/otp/verify', 'POST', { mobile, otp });
  },

  getNotifications() {
    return this.request('/api/notifications');
  },

  markNotificationRead(id) {
    return this.request('/api/notifications/read', 'POST', { id });
  },

  getSystemInfo() {
    return this.request('/api/system-info');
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
