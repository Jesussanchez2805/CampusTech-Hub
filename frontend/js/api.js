/* Cliente fetch centralizado + utilidades de UI */
const API_BASE = 'http://localhost:8080/api';

const UI = {
  escape(value) {
    return String(value ?? '').replace(/[&<>"']/g, c =>
      ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  },
  alert(message, type = 'info') {
    const box = document.getElementById('alert-box');
    if (!box) return;
    const el = document.createElement('div');
    el.className = `alert ${type}`;
    el.textContent = message;
    box.appendChild(el);
    setTimeout(() => el.remove(), 5000);
  },
  formatDate(iso) {
    if (!iso) return '';
    return new Date(iso).toLocaleString('es-CO', { dateStyle: 'medium', timeStyle: 'short' });
  }
};

const Api = {
  async request(path, { method = 'GET', body } = {}) {
    const headers = { 'Content-Type': 'application/json' };
    const token = localStorage.getItem('token');
    if (token) headers['Authorization'] = `Bearer ${token}`;

    let response;
    try {
      response = await fetch(`${API_BASE}${path}`, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
    } catch (e) {
      const msg = 'No se pudo conectar con el servidor';
      UI.alert(msg, 'error');
      throw new Error(msg);
    }

    if (response.status === 204) return null;

    let data = null;
    try { data = await response.json(); } catch (_) { /* cuerpo vacío */ }

    if (response.ok) return data;

    if (response.status === 401) {
      if (typeof Auth !== 'undefined') Auth.clearSession();
      const msg = data?.message || 'Sesión expirada o credenciales inválidas';
      UI.alert(msg, 'error');
      if (typeof App !== 'undefined') App.render();
      throw new Error(msg);
    }
    if (response.status === 403) {
      const msg = data?.message || 'No tienes permisos para realizar esta acción';
      UI.alert(msg, 'error');
      throw new Error(msg);
    }
    // 400, 409 y demás: mensaje exacto del backend
    const msg = data?.message || `Error inesperado (${response.status})`;
    UI.alert(msg, 'error');
    throw new Error(msg);
  },

  get: (p) => Api.request(p),
  post: (p, body) => Api.request(p, { method: 'POST', body }),
  put: (p, body) => Api.request(p, { method: 'PUT', body }),
  patch: (p, body) => Api.request(p, { method: 'PATCH', body }),
  del: (p) => Api.request(p, { method: 'DELETE' })
};
