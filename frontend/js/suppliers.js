let allSuppliers = [];

async function loadSuppliers() {
  try {
    allSuppliers = await API.get('/suppliers');
    renderSuppliers();
  } catch (err) { UI.toast(err.message, 'error'); }
}

function renderSuppliers() {
  const q = document.getElementById('supplierSearch').value.trim().toLowerCase();
  const canEdit = Auth.hasRole('ADMIN', 'MANAGER');
  const canDel = Auth.hasRole('ADMIN');
  const rows = allSuppliers.filter(s => !q
    || s.name.toLowerCase().includes(q)
    || s.supplierCode.toLowerCase().includes(q)
    || (s.contactPerson || '').toLowerCase().includes(q)
    || (s.contactEmail || '').toLowerCase().includes(q)
    || (s.suppliedProducts || []).join(' ').toLowerCase().includes(q));

  const tbody = document.getElementById('supplierTable');
  if (!rows.length) {
    tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No suppliers match your search.</td></tr>';
    return;
  }

  tbody.innerHTML = rows.map(s => {
    const rel = Number(s.reliabilityScore || 95);
    const barClass = rel >= 94 ? 'bg-success' : (rel >= 88 ? 'bg-warning' : 'bg-danger');
    return `
      <tr>
        <td>
          <div class="fw-bold">${UI.esc(s.name)}</div>
          <div class="small text-muted">${UI.esc(s.supplierCode)} · ${UI.esc(s.address || '')}</div>
        </td>
        <td>
          <div class="fw-semibold">${UI.esc(s.contactPerson || '—')}</div>
          <div class="small text-muted">${UI.esc(s.contactEmail)} · ${UI.esc(s.phone || '')}</div>
        </td>
        <td>
          <div>SLA: <b>${s.leadTimeDays} days</b></div>
          <div class="small text-muted">Actual Avg: ${Number(s.avgActualLeadTimeDays || s.leadTimeDays).toFixed(1)} days</div>
        </td>
        <td style="min-width:130px">
          <div class="small fw-semibold mb-1">${rel.toFixed(1)}%</div>
          <div class="progress" style="height:6px"><div class="progress-bar ${barClass}" style="width:${Math.min(100, rel)}%"></div></div>
        </td>
        <td>
          <span class="pill pill-info">${s.suppliedCount} SKUs</span>
          <div class="small text-muted mt-1" style="max-width:220px">${UI.esc((s.suppliedProducts || []).slice(0, 3).join(', '))}${s.suppliedCount > 3 ? '...' : ''}</div>
        </td>
        <td><span class="pill ${s.active ? 'pill-success' : 'pill-neutral'}">${s.active ? 'Active' : 'Archived'}</span></td>
        <td class="text-nowrap">
          ${canEdit ? `<button class="btn btn-sm btn-outline-secondary" onclick="editSupplier(${s.id})"><i class="fa-solid fa-pen"></i></button>` : ''}
          ${canDel ? `<button class="btn btn-sm btn-outline-danger" onclick="deleteSupplier(${s.id})"><i class="fa-solid fa-trash"></i></button>` : ''}
        </td>
      </tr>
    `;
  }).join('');
}

function editSupplier(id) {
  const s = allSuppliers.find(x => x.id === id);
  if (!s) return;
  document.getElementById('supplierModalTitle').textContent = `Edit ${s.supplierCode}`;
  document.getElementById('s_edit_id').value = s.id;
  document.getElementById('s_code').value = s.supplierCode;
  document.getElementById('s_name').value = s.name;
  document.getElementById('s_contact').value = s.contactPerson || '';
  document.getElementById('s_email').value = s.contactEmail;
  document.getElementById('s_phone').value = s.phone || '';
  document.getElementById('s_lead').value = s.leadTimeDays;
  document.getElementById('s_address').value = s.address || '';
  UI.openModal('supplierModal');
}

async function deleteSupplier(id) {
  if (!confirm('Remove or archive this supplier?')) return;
  try {
    await API.del(`/suppliers/${id}`);
    UI.toast('Supplier removed/archived', 'success');
    loadSuppliers();
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', () => {
  loadSuppliers();
  document.getElementById('supplierSearch').addEventListener('input', renderSuppliers);
  document.getElementById('btnAddSupplier')?.addEventListener('click', () => {
    document.getElementById('supplierModalTitle').textContent = 'Add New Supplier';
    document.getElementById('supplierForm').reset();
    document.getElementById('s_edit_id').value = '';
    UI.openModal('supplierModal');
  });

  document.getElementById('supplierForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const id = document.getElementById('s_edit_id').value;
    const payload = {
      supplierCode: document.getElementById('s_code').value.trim(),
      name: document.getElementById('s_name').value.trim(),
      contactPerson: document.getElementById('s_contact').value.trim(),
      contactEmail: document.getElementById('s_email').value.trim(),
      phone: document.getElementById('s_phone').value.trim(),
      leadTimeDays: Number(document.getElementById('s_lead').value),
      address: document.getElementById('s_address').value.trim(),
      active: true
    };
    try {
      if (id) await API.put(`/suppliers/${id}`, payload);
      else await API.post('/suppliers', payload);
      UI.toast('Supplier saved', 'success');
      UI.closeModal('supplierModal');
      loadSuppliers();
    } catch (err) { UI.toast(err.message, 'error'); }
  });
});
