/* Catálogo de talleres, detalle en tiempo real e inscripciones del rol USER */
const WORKSHOP_STATUSES = ['PROGRAMADO', 'EN_CURSO', 'FINALIZADO', 'CANCELADO'];

const Workshops = {
  catalog: [],
  enrolledWorkshopIds: new Set(),
  filters: { status: '', category: '' },
  activeDetailId: null,

  init() {
    const catalogRoot = document.getElementById('catalog-root');
    const enrollmentsRoot = document.getElementById('my-enrollments-root');
    const detailModal = document.getElementById('workshop-detail-modal');
    const detailClose = document.getElementById('workshop-detail-close');

    if (catalogRoot) {
      catalogRoot.addEventListener('submit', e => this.onFilterSubmit(e));
      catalogRoot.addEventListener('click', e => this.onCatalogClick(e));
    }
    if (enrollmentsRoot) {
      enrollmentsRoot.addEventListener('click', e => this.onEnrollmentsClick(e));
    }
    if (detailClose) {
      detailClose.addEventListener('click', () => this.closeDetailModal());
    }
    if (detailModal) {
      detailModal.addEventListener('click', e => {
        if (e.target.id === 'workshop-detail-modal') {
          this.closeDetailModal();
          return;
        }
        const btn = e.target.closest('button[data-action="enroll"]');
        if (btn) this.enroll(Number(btn.dataset.id), btn);
      });
    }
  },

  async loadCatalog() {
    const root = document.getElementById('catalog-root');
    if (!root) return;

    const session = Auth.getSession();
    const isUser = session?.role === 'USER';
    const params = new URLSearchParams();
    if (this.filters.status) params.set('status', this.filters.status);
    if (this.filters.category) params.set('category', this.filters.category);
    const query = params.toString() ? `?${params.toString()}` : '';

    try {
      const [workshops, enrollments] = await Promise.all([
        Api.get(`/workshops${query}`),
        isUser ? Api.get('/enrollments/my') : Promise.resolve([])
      ]);
      this.catalog = workshops || [];
      this.enrolledWorkshopIds = new Set((enrollments || []).map(e => e.workshopId));
      const availableCount = this.catalog.filter(w =>
        w.status === 'PROGRAMADO' && Number(w.availableSpots ?? 0) > 0).length;
      const count = document.getElementById('workshop-count');
      if (count) count.textContent = String(availableCount);
      this.renderCatalog(isUser);
    } catch (_) { /* alerta ya mostrada por Api */ }
  },

  renderCatalog(isUser) {
    const root = document.getElementById('catalog-root');
    const filterBar = `
      <form id="catalog-filter-form" class="card filters-bar">
        <label>Estado
          <select id="filter-status">
            <option value="">Todos</option>
            ${WORKSHOP_STATUSES.map(s =>
              `<option value="${s}" ${this.filters.status === s ? 'selected' : ''}>${s}</option>`
            ).join('')}
          </select>
        </label>
        <label>Categoría
          <input id="filter-category" type="text" placeholder="Ej. Spring Boot" value="${UI.escape(this.filters.category)}">
        </label>
        <div class="actions">
          <button type="submit" class="btn primary">Filtrar</button>
          <button type="button" class="btn" data-action="clear-filters">Limpiar</button>
        </div>
      </form>`;

    if (!this.catalog.length) {
      root.innerHTML = `${filterBar}<div class="card"><p class="muted">No se encontraron talleres con los filtros aplicados.</p></div>`;
      return;
    }

    const cards = this.catalog.map(w => {
      const actionHtml = isUser ? this.renderEnrollAction(w) : '';
      return `
        <article class="card workshop-card" data-id="${w.id}">
          <div>
            <div class="workshop-card-head">
              <h3>${UI.escape(w.title)}</h3>
              <span class="badge ${UI.escape(w.status)}">${UI.escape(w.status)}</span>
            </div>
            <p class="muted workshop-meta">${UI.escape(w.category)} · Mentor: ${UI.escape(w.mentorName)}</p>
            <p class="workshop-meta">${UI.formatDate(w.eventDateTime)}</p>
          </div>
          <div class="workshop-spots">
            Cupos disponibles: <strong>${w.availableSpots ?? 0}</strong> de ${w.maxCapacity}
            <span class="muted">(${w.occupiedSpots ?? 0} ocupados)</span>
          </div>
          <div class="row-actions">
            <button type="button" class="btn" data-action="detail" data-id="${w.id}">Ver detalle</button>
            ${actionHtml}
          </div>
        </article>`;
    }).join('');

    root.innerHTML = `${filterBar}<div class="catalog-grid">${cards}</div>`;
  },

  renderEnrollAction(workshop) {
    if (this.enrolledWorkshopIds.has(workshop.id)) {
      return '<button type="button" class="btn" disabled>Ya inscrito</button>';
    }
    if (workshop.status !== 'PROGRAMADO') {
      return '<button type="button" class="btn" disabled>No disponible</button>';
    }
    if ((workshop.availableSpots ?? 0) <= 0) {
      return '<button type="button" class="btn" disabled>Sin cupos</button>';
    }
    return `<button type="button" class="btn primary" data-action="enroll" data-id="${workshop.id}">Inscribirme</button>`;
  },

  onFilterSubmit(e) {
    if (e.target.id !== 'catalog-filter-form') return;
    e.preventDefault();
    this.filters.status = document.getElementById('filter-status')?.value || '';
    this.filters.category = (document.getElementById('filter-category')?.value || '').trim();
    this.loadCatalog();
  },

  onCatalogClick(e) {
    const btn = e.target.closest('button[data-action]');
    if (!btn) return;
    const action = btn.dataset.action;
    if (action === 'clear-filters') {
      this.filters = { status: '', category: '' };
      this.loadCatalog();
      return;
    }
    const id = Number(btn.dataset.id);
    if (action === 'detail') this.showDetail(id);
    if (action === 'enroll') this.enroll(id, btn);
  },

  async showDetail(workshopId) {
    try {
      const w = await Api.get(`/workshops/${workshopId}`);
      this.activeDetailId = workshopId;
      const isUser = Auth.getSession()?.role === 'USER';
      document.getElementById('workshop-detail-title').textContent = w.title;
      document.getElementById('workshop-detail-body').innerHTML = `
        <span class="badge ${UI.escape(w.status)}">${UI.escape(w.status)}</span>
        <div class="detail-grid">
          <div><span class="muted">Categoría:</span> <strong>${UI.escape(w.category)}</strong></div>
          <div><span class="muted">Mentor:</span> <strong>${UI.escape(w.mentorName)}</strong></div>
          <div><span class="muted">Fecha y hora:</span> <strong>${UI.formatDate(w.eventDateTime)}</strong></div>
          <div><span class="muted">Cupos:</span> <strong>${w.availableSpots ?? 0} disponibles / ${w.maxCapacity} totales</strong></div>
        </div>
        <p class="detail-desc">${UI.escape(w.description)}</p>
        <div class="actions">
          ${isUser ? this.renderEnrollAction(w) : ''}
        </div>`;
      document.getElementById('workshop-detail-modal').classList.remove('hidden');
    } catch (_) { /* alerta ya mostrada */ }
  },

  closeDetailModal() {
    this.activeDetailId = null;
    document.getElementById('workshop-detail-modal')?.classList.add('hidden');
  },

  async enroll(workshopId, triggerBtn) {
    if (triggerBtn) triggerBtn.disabled = true;
    try {
      await Api.post(`/workshops/${workshopId}/enroll`);
      UI.alert('Inscripción confirmada correctamente', 'success');
      await this.loadCatalog();
      if (this.activeDetailId === workshopId) {
        await this.showDetail(workshopId);
      }
    } catch (_) {
      if (triggerBtn) triggerBtn.disabled = false;
    }
  },

  async loadMyEnrollments() {
    const root = document.getElementById('my-enrollments-root');
    if (!root) return;
    try {
      const list = (await Api.get('/enrollments/my')) || [];
      this.enrolledWorkshopIds = new Set(list.map(e => e.workshopId));
      this.renderMyEnrollments(list);
    } catch (_) { /* alerta ya mostrada */ }
  },

  renderMyEnrollments(list) {
    const root = document.getElementById('my-enrollments-root');
    if (!list.length) {
      root.innerHTML = '<div class="card"><p class="muted">Aún no estás inscrito en ningún taller.</p></div>';
      return;
    }
    root.innerHTML = `
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>Taller</th>
              <th>Mentor</th>
              <th>Fecha taller</th>
              <th>Inscrito</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            ${list.map(e => {
              const canCancel = e.workshopStatus === 'PROGRAMADO';
              return `
                <tr>
                  <td>${UI.escape(e.workshopTitle)}<br><span class="muted">${UI.escape(e.category)}</span></td>
                  <td>${UI.escape(e.mentorName)}</td>
                  <td>${UI.formatDate(e.eventDateTime)}</td>
                  <td>${UI.formatDate(e.enrolledAt)}</td>
                  <td><span class="badge ${UI.escape(e.workshopStatus)}">${UI.escape(e.workshopStatus)}</span></td>
                  <td>
                    <button type="button" class="btn ${canCancel ? 'danger' : ''}"
                      data-action="cancel-enrollment" data-workshop-id="${e.workshopId}"
                      ${canCancel ? '' : 'disabled'}>
                      ${canCancel ? 'Cancelar inscripción' : 'No cancelable'}
                    </button>
                  </td>
                </tr>`;
            }).join('')}
          </tbody>
        </table>
      </div>`;
  },

  onEnrollmentsClick(e) {
    const btn = e.target.closest('button[data-action="cancel-enrollment"]');
    if (!btn) return;
    this.cancelEnrollment(Number(btn.dataset.workshopId), btn);
  },

  async cancelEnrollment(workshopId, triggerBtn) {
    if (triggerBtn) triggerBtn.disabled = true;
    try {
      await Api.del(`/workshops/${workshopId}/enroll`);
      UI.alert('Inscripción cancelada. Cupo liberado.', 'success');
      await this.loadMyEnrollments();
    } catch (_) {
      if (triggerBtn) triggerBtn.disabled = false;
    }
  }
};
