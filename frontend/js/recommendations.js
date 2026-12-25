async function loadAlerts() {
  const status = document.getElementById('alertStatusFilter').value;
  const canProcure = Auth.hasRole('ADMIN', 'MANAGER');
  try {
    const alerts = await API.get(`/alerts?status=${status}`);
    const tbody = document.getElementById('alertsTable');
    if (!alerts.length) {
      tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted py-4">No alerts for this filter.</td></tr>';
      return;
    }
    tbody.innerHTML = alerts.map(a => {
      const pClass = a.priority === 'CRITICAL' ? 'pill-danger' : (a.priority === 'HIGH' ? 'pill-warning' : 'pill-info');
      const sClass = a.status === 'PENDING' ? 'pill-warning' : (a.status === 'ORDERED' ? 'pill-info' : 'pill-success');
      return `
        <tr>
          <td><span class="pill ${pClass}">${UI.esc(a.priority)}</span></td>
          <td><div class="fw-bold">${UI.esc(a.productName)}</div><div class="small text-muted">${UI.esc(a.sku)}</div></td>
          <td><b class="text-danger">${a.currentQty}</b> / <span class="text-muted">${a.dynamicRop || a.reorderLevel}</span></td>
          <td class="fw-bold text-primary">+${a.recommendedQty}</td>
          <td class="small">${UI.esc(a.supplierName)}<br><span class="text-muted">${a.supplierLeadTimeDays}d lead</span></td>
          <td class="small" style="max-width:260px">${UI.esc(a.reason || '')}</td>
          <td><span class="pill ${sClass}">${UI.esc(a.status)}</span></td>
          <td class="text-nowrap">
            ${canProcure && a.status === 'PENDING' ? `<button class="btn btn-sm btn-primary" onclick="issuePoFromAlert(${a.id})"><i class="fa-solid fa-file-invoice me-1"></i>Issue PO</button>` : ''}
            ${canProcure && a.status === 'PENDING' ? `<button class="btn btn-sm btn-outline-secondary ms-1" onclick="dismissAlert(${a.id})" title="Dismiss"><i class="fa-solid fa-xmark"></i></button>` : ''}
          </td>
        </tr>
      `;
    }).join('');
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function loadPurchaseOrders() {
  try {
    const pos = await API.get('/purchase-orders');
    const tbody = document.getElementById('poTable');
    if (!pos.length) {
      tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted py-4">No purchase orders created yet.</td></tr>';
      return;
    }
    tbody.innerHTML = pos.map(po => {
      const sClass = po.status === 'RECEIVED' ? 'pill-success' : (po.status === 'CANCELLED' ? 'pill-neutral' : 'pill-info');
      const itemText = (po.items || []).map(i => `${i.sku} × ${i.orderedQty}`).join(', ');
      return `
        <tr>
          <td class="fw-bold">${UI.esc(po.poNumber)}</td>
          <td>${UI.esc(po.supplierName)}</td>
          <td><span class="pill pill-neutral">${UI.esc(po.warehouseCode)}</span></td>
          <td class="small">${UI.esc(itemText)}</td>
          <td class="fw-bold">${UI.inr(po.totalAmount)}</td>
          <td class="small">${UI.esc(po.expectedDeliveryDate || '—')}${po.actualDeliveryDate ? `<br><span class="text-success">Rcvd: ${po.actualDeliveryDate}</span>` : ''}</td>
          <td><span class="pill ${sClass}">${UI.esc(po.status)}</span></td>
          <td>
            ${po.status !== 'RECEIVED' && po.status !== 'CANCELLED'
              ? `<button class="btn btn-sm btn-success" onclick="receiveGrn(${po.id})"><i class="fa-solid fa-truck-ramp-box me-1"></i>Receive GRN</button>`
              : '<span class="small text-muted">Completed</span>'}
          </td>
        </tr>
      `;
    }).join('');
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function issuePoFromAlert(alertId) {
  try {
    const po = await API.post(`/alerts/${alertId}/create-po`, {});
    UI.toast(`Purchase Order ${po.poNumber} issued to ${po.supplierName}`, 'success');
    await Promise.all([loadAlerts(), loadPurchaseOrders()]);
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function dismissAlert(alertId) {
  try {
    await API.put(`/alerts/${alertId}/status`, { status: 'DISMISSED' });
    UI.toast('Alert dismissed', 'success');
    loadAlerts();
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function receiveGrn(poId) {
  if (!confirm('Confirm physical goods receipt (GRN)? This will immediately credit warehouse stock and update supplier SLA metrics.')) return;
  try {
    const po = await API.post(`/purchase-orders/${poId}/receive`, {});
    UI.toast(`GRN completed for ${po.poNumber}! Warehouse stock replenished.`, 'success');
    await Promise.all([loadAlerts(), loadPurchaseOrders()]);
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', async () => {
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      document.querySelectorAll('.tab-pane-custom').forEach(p => p.classList.add('d-none'));
      btn.classList.add('active');
      document.getElementById(btn.dataset.tab).classList.remove('d-none');
    });
  });

  const [products, suppliers, warehouses] = await Promise.all([
    API.get('/products'), API.get('/suppliers'), API.get('/warehouses')
  ]);
  document.getElementById('po_product').innerHTML = products.map(p => `<option value="${p.id}" data-sup="${p.supplierId}">${UI.esc(p.sku)} — ${UI.esc(p.name)}</option>`).join('');
  document.getElementById('po_supplier').innerHTML = suppliers.map(s => `<option value="${s.id}">${UI.esc(s.name)}</option>`).join('');
  document.getElementById('po_warehouse').innerHTML = warehouses.map(w => `<option value="${w.id}">${UI.esc(w.code)} — ${UI.esc(w.name)}</option>`).join('');

  document.getElementById('alertStatusFilter').addEventListener('change', loadAlerts);
  await Promise.all([loadAlerts(), loadPurchaseOrders()]);

  document.getElementById('poForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      const po = await API.post('/purchase-orders', {
        productId: Number(document.getElementById('po_product').value),
        supplierId: Number(document.getElementById('po_supplier').value),
        warehouseId: Number(document.getElementById('po_warehouse').value),
        quantity: Number(document.getElementById('po_qty').value),
        notes: document.getElementById('po_notes').value.trim()
      });
      UI.toast(`Created Purchase Order ${po.poNumber}`, 'success');
      UI.closeModal('poModal');
      loadPurchaseOrders();
    } catch (err) { UI.toast(err.message, 'error'); }
  });
});
