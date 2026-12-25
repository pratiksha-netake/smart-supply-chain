/**
 * SmartSupply AI — Core API Client, JWT Auth Manager, RBAC Shell & UI Helpers
 */
const API_BASE = window.SMARTSUPPLY_API_BASE || '/api/v1';

const Auth = {
  getToken() { return localStorage.getItem('ss_token'); },
  getUser() {
    try { return JSON.parse(localStorage.getItem('ss_user') || 'null'); }
    catch { return null; }
  },
  setSession(token, user) {
    localStorage.setItem('ss_token', token);
    localStorage.setItem('ss_user', JSON.stringify(user));
  },
  clearSession() {
    localStorage.removeItem('ss_token');
    localStorage.removeItem('ss_user');
  },
  hasRole(...roles) {
    const u = this.getUser();
    return !!u && roles.includes(u.role);
  },
  requireLogin() {
    if (!this.getToken() || !this.getUser()) {
      window.location.href = 'index.html';
      return false;
    }
    return true;
  },
  logout() {
    this.clearSession();
    window.location.href = 'index.html';
  }
};

const API = {
  async request(path, options = {}) {
    const token = Auth.getToken();
    const headers = Object.assign({}, options.headers || {});
    if (token) headers['Authorization'] = `Bearer ${token}`;
    if (!(options.body instanceof FormData) && !headers['Content-Type']) {
      headers['Content-Type'] = 'application/json';
    }

    const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
    if (res.status === 401) {
      Auth.clearSession();
      window.location.href = 'index.html';
      throw new Error('Session expired. Please sign in again.');
    }
    const ct = res.headers.get('content-type') || '';
    const data = ct.includes('application/json') ? await res.json() : await res.text();
    if (!res.ok) {
      const msg = (data && data.message) ? data.message : (typeof data === 'string' && data ? data : `HTTP ${res.status}`);
      throw new Error(msg);
    }
    return data;
  },
  get(path) { return this.request(path, { method: 'GET' }); },
  post(path, body) { return this.request(path, { method: 'POST', body: JSON.stringify(body ?? {}) }); },
  put(path, body) { return this.request(path, { method: 'PUT', body: JSON.stringify(body ?? {}) }); },
  del(path) { return this.request(path, { method: 'DELETE' }); },
  upload(path, formData) { return this.request(path, { method: 'POST', body: formData }); },
  async downloadCsv(path, filename) {
    const token = Auth.getToken();
    const res = await fetch(`${API_BASE}${path}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    });
    if (!res.ok) throw new Error('Export failed');
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  }
};

const UI = {
  inr(val) {
    const num = Number(val || 0);
    return '₹' + num.toLocaleString('en-IN', { maximumFractionDigits: 2 });
  },
  num(val) {
    return Number(val || 0).toLocaleString('en-IN');
  },
  esc(str) {
    return String(str ?? '').replace(/[&<>"']/g, s => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[s]));
  },
  toast(message, type = 'default') {
    let el = document.getElementById('toast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'toast';
      el.className = 'toast-msg';
      document.body.appendChild(el);
    }
    el.textContent = message;
    el.className = `toast-msg show ${type}`;
    clearTimeout(this._toastTimer);
    this._toastTimer = setTimeout(() => el.classList.remove('show'), 3400);
  },
  openModal(id) { document.getElementById(id)?.classList.add('show'); },
  closeModal(id) { document.getElementById(id)?.classList.remove('show'); },
  initials(name) {
    return String(name || 'U').split(' ').filter(Boolean).slice(0, 2).map(s => s[0].toUpperCase()).join('');
  }
};

const NAV_ITEMS = [
  { key: 'dashboard', label: 'Dashboard', icon: 'fa-gauge-high', href: 'dashboard.html' },
  { key: 'products', label: 'Products Catalog', icon: 'fa-boxes-stacked', href: 'products.html' },
  { key: 'suppliers', label: 'Suppliers', icon: 'fa-truck-field', href: 'suppliers.html' },
  { key: 'warehouses', label: 'Warehouses', icon: 'fa-warehouse', href: 'warehouses.html' },
  { key: 'inventory', label: 'Inventory & Ledger', icon: 'fa-clipboard-list', href: 'inventory.html' },
  { key: 'sales', label: 'Sales & CSV Import', icon: 'fa-cart-shopping', href: 'sales.html' },
  { key: 'prediction', label: 'AI Demand Forecast', icon: 'fa-brain', href: 'demand-prediction.html' },
  { key: 'recommendations', label: 'Reorders & POs', icon: 'fa-bell-concierge', href: 'recommendations.html' },
  { key: 'reports', label: 'Reports & Audit', icon: 'fa-file-chart-column', href: 'reports.html' },
  { key: 'profile', label: 'Profile & Users', icon: 'fa-user-shield', href: 'profile.html' }
];

function initAppShell() {
  const pageKey = document.body.dataset.page;
  if (!pageKey || pageKey === 'login') return;
  if (!Auth.requireLogin()) return;

  const user = Auth.getUser();
  const nav = document.getElementById('navLinks');
  if (nav) {
    nav.innerHTML = NAV_ITEMS.map(item => `
      <a class="nav-link-item ${item.key === pageKey ? 'active' : ''}" href="${item.href}">
        <i class="fa-solid ${item.icon}"></i>
        <span>${item.label}</span>
      </a>
    `).join('');
  }

  document.querySelectorAll('[data-user-name]').forEach(el => el.textContent = user.fullName || user.email);
  document.querySelectorAll('[data-user-role]').forEach(el => el.textContent = user.role);
  document.querySelectorAll('[data-user-avatar]').forEach(el => el.textContent = UI.initials(user.fullName || user.email));

  // Role-based DOM gating: elements with data-roles="ADMIN,MANAGER"
  document.querySelectorAll('[data-roles]').forEach(el => {
    const allowed = el.dataset.roles.split(',').map(s => s.trim());
    if (!allowed.includes(user.role)) el.style.display = 'none';
  });

  // Mobile sidebar toggle
  document.querySelector('[data-menu]')?.addEventListener('click', () => {
    document.querySelector('.sidebar')?.classList.toggle('open');
  });

  // Modal close handlers
  document.querySelectorAll('[data-close]').forEach(btn => {
    btn.addEventListener('click', () => btn.closest('.modal-overlay')?.classList.remove('show'));
  });

  // Live pending alerts badge
  API.get('/alerts?status=PENDING').then(alerts => {
    const badge = document.getElementById('topAlertCount');
    if (badge) {
      badge.textContent = alerts.length;
      badge.style.display = alerts.length > 0 ? 'flex' : 'none';
    }
  }).catch(() => {});
}

document.addEventListener('DOMContentLoaded', initAppShell);
