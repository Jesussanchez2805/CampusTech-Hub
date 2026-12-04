/* Orquestación: vistas, navegación por rol y arranque */
const App = {
  current: null,

  init() {
    document.getElementById('login-form').addEventListener('submit', async e => {
      e.preventDefault();
      try {
        await Auth.login(
          document.getElementById('login-email').value.trim(),
          document.getElementById('login-password').value);
        document.getElementById('login-form').reset();
        this.render();
      } catch (_) { /* alerta ya mostrada */ }
    });
    document.getElementById('logout-btn').addEventListener('click', () => Auth.logout());
    document.getElementById('nav').addEventListener('click', e => {
      const btn = e.target.closest('button[data-target]');
      if (btn) this.show(btn.dataset.target);
    });
    Admin.init();
    if (typeof Workshops !== 'undefined' && typeof Workshops.init === 'function') Workshops.init();
    this.render();
  },

  render() {
    const session = Auth.getSession();
    document.getElementById('login-view').classList.toggle('hidden', !!session);
    document.getElementById('app-view').classList.toggle('hidden', !session);
    if (!session) return;

    Auth.renderTopbar(session);
    const sections = Auth.sectionsFor(session.role);
    document.getElementById('nav').innerHTML = sections
      .map(s => `<button data-target="${s.id}">${UI.escape(s.label)}</button>`).join('');
    this.show(sections[0].id);
  },

  show(id) {
    this.current = id;
    document.querySelectorAll('[data-section]').forEach(sec =>
      sec.classList.toggle('hidden', sec.dataset.section !== id));
    document.querySelectorAll('#nav button').forEach(b =>
      b.classList.toggle('active', b.dataset.target === id));

    // Cada módulo carga sus datos al mostrarse
    if (id === 'admin-workshops') Admin.loadWorkshops();
    if (typeof Workshops !== 'undefined') {
      if (id === 'catalog' && Workshops.loadCatalog) Workshops.loadCatalog();
      if (id === 'my-enrollments' && Workshops.loadMyEnrollments) Workshops.loadMyEnrollments();
    }
  }
};

document.addEventListener('DOMContentLoaded', () => App.init());
