/* Panel ADMIN: talleres, inscritos y registro de usuarios */
const STATUSES = ['PROGRAMADO', 'EN_CURSO', 'FINALIZADO', 'CANCELADO'];

const Admin = {
  workshops: [],

  init() {
    document.getElementById('workshop-form').addEventListener('submit', e => this.saveWorkshop(e));
    document.getElementById('w-cancel').addEventListener('click', () => this.resetForm());
    document.getElementById('user-form').addEventListener('submit', e => this.registerUser(e));
    document.getElementById('attendees-close').addEventListener('click', () => this.closeModal());
    document.getElementById('attendees-modal').addEventListener('click', e => {
      if (e.target.id === 'attendees-modal') this.closeModal();
    });
    document.getElementById('admin-workshops-body').addEventListener('click', e => this.onTableClick(e));
    document.getElementById('admin-workshops-body').addEventListener('change', e => this.onStatusChange(e));
  },

  async loadWorkshops() {
    try {
      this.workshops = await Api.get('/workshops');
      this.renderTable();
    } catch (_) { /* alerta ya mostrada */ }
  },

  renderTable() {
    const body = document.getElementById('admin-workshops-body');
    if (!this.workshops.length) {
      body.innerHTML = '<tr><td colspan="6" class="muted">No hay talleres registrados.</td></tr>';
      return;
    }
    body.innerHTML = this.workshops.map(w => `
      <tr data-id="${w.id}">
        <td>${UI.escape(w.title)}<br><span class="muted">${UI.escape(w.category)}</span></td>
        <td>${UI.escape(w.mentorName)}</td>
        <td>${UI.formatDate(w.eventDateTime)}</td>
        <td>${w.occupiedSpots ?? 0}/${w.maxCapacity}</td>
        <td>
          <select data-action="status" aria-label="Estado">
            ${STATUSES.map(s => `<option value="${s}" ${s === w.status ? 'selected' : ''}>${s}</option>`).join('')}
          </select>
        </td>
        <td><div class="row-actions">
          <button class="btn" data-action="edit">Editar</button>
          <button class="btn" data-action="attendees">Inscritos</button>
        </div></td>
      </tr>`).join('');
  },

  onTableClick(e) {
    const btn = e.target.closest('button[data-action]');
    if (!btn) return;
    const id = Number(btn.closest('tr').dataset.id);
    if (btn.dataset.action === 'edit') this.startEdit(id);
    if (btn.dataset.action === 'attendees') this.showAttendees(id);
  },

  async onStatusChange(e) {
    if (e.target.dataset.action !== 'status') return;
    const id = Number(e.target.closest('tr').dataset.id);
    try {
      await Api.patch(`/workshops/${id}/status`, { status: e.target.value });
      UI.alert('Estado actualizado', 'success');
    } catch (_) { /* revertir selección */ }
    this.loadWorkshops();
  },

  startEdit(id) {
    const w = this.workshops.find(x => x.id === id);
    if (!w) return;
    document.getElementById('w-id').value = w.id;
    document.getElementById('w-title').value = w.title;
    document.getElementById('w-mentor').value = w.mentorName;
    document.getElementById('w-category').value = w.category;
    document.getElementById('w-datetime').value = (w.eventDateTime || '').slice(0, 16);
    document.getElementById('w-capacity').value = w.maxCapacity;
    document.getElementById('w-description').value = w.description;
    document.getElementById('workshop-form-title').textContent = `Editar taller #${w.id}`;
    document.getElementById('w-submit').textContent = 'Guardar cambios';
    document.getElementById('w-cancel').classList.remove('hidden');
    document.getElementById('workshop-form').scrollIntoView({ behavior: 'smooth' });
  },

  resetForm() {
    document.getElementById('workshop-form').reset();
    document.getElementById('w-id').value = '';
    document.getElementById('workshop-form-title').textContent = 'Nuevo taller';
    document.getElementById('w-submit').textContent = 'Crear taller';
    document.getElementById('w-cancel').classList.add('hidden');
  },

  async saveWorkshop(e) {
    e.preventDefault();
    const id = document.getElementById('w-id').value;
    const payload = {
      title: document.getElementById('w-title').value.trim(),
      description: document.getElementById('w-description').value.trim(),
      mentorName: document.getElementById('w-mentor').value.trim(),
      category: document.getElementById('w-category').value.trim(),
      eventDateTime: document.getElementById('w-datetime').value,
      maxCapacity: Number(document.getElementById('w-capacity').value)
    };
    try {
      if (id) await Api.put(`/workshops/${id}`, payload);
      else await Api.post('/workshops', payload);
      UI.alert(id ? 'Taller actualizado' : 'Taller creado', 'success');
      this.resetForm();
      this.loadWorkshops();
    } catch (_) { /* alerta ya mostrada */ }
  },

  async showAttendees(workshopId) {
    const w = this.workshops.find(x => x.id === workshopId);
    try {
      const list = await Api.get(`/workshops/${workshopId}/enrollments`);
      document.getElementById('attendees-title').textContent = `Inscritos: ${w ? w.title : '#' + workshopId}`;
      document.getElementById('attendees-body').innerHTML = list.length
        ? `<table class="table"><thead><tr><th>Nombre</th><th>Correo</th><th>Inscrito</th></tr></thead><tbody>
            ${list.map(a => `<tr><td>${UI.escape(a.userName)}</td><td>${UI.escape(a.userEmail)}</td><td>${UI.formatDate(a.enrolledAt)}</td></tr>`).join('')}
           </tbody></table>`
        : '<p class="muted">Aún no hay inscritos.</p>';
      document.getElementById('attendees-modal').classList.remove('hidden');
    } catch (_) { /* alerta ya mostrada */ }
  },

  closeModal() {
    document.getElementById('attendees-modal').classList.add('hidden');
  },

  async registerUser(e) {
    e.preventDefault();
    const payload = {
      name: document.getElementById('u-name').value.trim(),
      email: document.getElementById('u-email').value.trim(),
      password: document.getElementById('u-password').value,
      role: document.getElementById('u-role').value
    };
    try {
      await Api.post('/users', payload);
      UI.alert('Usuario registrado correctamente', 'success');
      document.getElementById('user-form').reset();
    } catch (_) { /* alerta ya mostrada */ }
  }
};
