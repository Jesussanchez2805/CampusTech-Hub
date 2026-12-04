/* Sesión, login y barra superior por rol */
const Auth = {
  getSession() {
    const token = localStorage.getItem('token');
    if (!token) return null;
    return {
      token,
      email: localStorage.getItem('email'),
      name: localStorage.getItem('name'),
      role: localStorage.getItem('role')
    };
  },
  saveSession({ token, email, name, role }) {
    localStorage.setItem('token', token);
    localStorage.setItem('email', email);
    localStorage.setItem('name', name);
    localStorage.setItem('role', role);
  },
  clearSession() {
    ['token', 'email', 'name', 'role'].forEach(k => localStorage.removeItem(k));
  },
  async login(email, password) {
    const data = await Api.post('/auth/login', { email, password });
    this.saveSession(data);
    return data;
  },
  logout() {
    this.clearSession();
    App.render();
  },
  // Secciones disponibles por rol
  sectionsFor(role) {
    if (role === 'ADMIN') {
      return [
        { id: 'catalog', label: 'Catálogo' },
        { id: 'admin-workshops', label: 'Gestión de Talleres' },
        { id: 'admin-users', label: 'Gestión de Usuarios' }
      ];
    }
    return [
      { id: 'catalog', label: 'Catálogo' },
      { id: 'my-enrollments', label: 'Mis Inscripciones' }
    ];
  },
  renderTopbar(session) {
    document.getElementById('user-info').textContent = `${session.name} · ${session.role}`;
  }
};
