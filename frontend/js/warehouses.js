async function loadWarehouses() {
  try {
    const [warehouses, products, movements] = await Promise.all([
      API.get('/warehouses'),
      API.get('/products'),
      API.get('/inventory/movements')
    ]);

    document.getElementById('warehouseGrid').innerHTML = warehouses.map(w => `
      <div class="card-panel card-body-pad">
        <div class="d-flex justify-content-between align-items-start mb-2">
          <div>
            <span class="pill pill-info mb-1">${UI.esc(w.code)}</span>
            <h4 class="fw-bold fs-6 mb-0">${UI.esc(w.name)}</h4>
            <div class="small text-muted"><i class="fa-solid fa-location-dot me-1"></i>${UI.esc(w.location)}</div>
          </div>
          <div class="stat-icon icon-blue" style="width:40px;height:40px"><i class="fa-solid fa-warehouse"></i></div>
        </div>
        <div class="d-flex justify-content-between small mt-3 mb-1">
          <span>Units Stored: <b>${UI.num(w.totalUnits)}</b> / ${UI.num(w.capacityUnits)}</span>
          <b>${w.utilizationPct}%</b>
        </div>
        <div class="progress mb-3" style="height:7px">
          <div class="progress-bar bg-primary" style="width:${Math.min(100, Math.max(4, w.utilizationPct))}%"></div>
        </div>
        <div class="d-flex justify-content-between small text-muted border-top pt-2">
          <span>Active SKUs: <b>${w.skuCount}</b></span>
          <span>Manager: <b>${UI.esc(w.managerName || 'Unassigned')}</b></span>
        </div>
      </div>
    `).join('');

    const whOpts = warehouses.map(w => `<option value="${w.id}">${UI.esc(w.code)} — ${UI.esc(w.name)}</option>`).join('');
    document.getElementById('t_from').innerHTML = whOpts;
    document.getElementById('t_to').innerHTML = whOpts;
    if (warehouses.length > 1) document.getElementById('t_to').selectedIndex = 1;

    document.getElementById('t_product').innerHTML = products
      .map(p => `<option value="${p.id}">${UI.esc(p.sku)} — ${UI.esc(p.name)} (Total: ${p.totalStock})</option>`).join('');

    const tbody = document.getElementById('transferLedger');
    tbody.innerHTML = movements.slice(0, 20).map(m => `
      <tr>
        <td class="fw-semibold">${UI.esc(m.referenceCode || '—')}</td>
        <td>${UI.esc(m.productName)} <span class="text-muted small">(${UI.esc(m.sku)})</span></td>
        <td><span class="pill pill-neutral">${UI.esc(m.warehouseCode)}</span></td>
        <td><span class="pill ${m.quantityDelta > 0 ? 'pill-success' : 'pill-warning'}">${UI.esc(m.movementType)}</span></td>
        <td class="fw-bold ${m.quantityDelta > 0 ? 'text-success' : 'text-danger'}">${m.quantityDelta > 0 ? '+' : ''}${m.quantityDelta}</td>
        <td>${m.balanceAfter}</td>
        <td class="small">${UI.esc(m.performedBy || '—')}</td>
        <td class="small text-muted">${String(m.createdAt || '').replace('T', ' ').slice(0, 16)}</td>
      </tr>
    `).join('');
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', () => {
  loadWarehouses();

  document.getElementById('transferForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      const res = await API.post('/warehouses/transfer', {
        productId: Number(document.getElementById('t_product').value),
        fromWarehouseId: Number(document.getElementById('t_from').value),
        toWarehouseId: Number(document.getElementById('t_to').value),
        quantity: Number(document.getElementById('t_qty').value),
        notes: document.getElementById('t_notes').value.trim()
      });
      UI.toast(`Transfer ${res.referenceCode} completed (${res.fromWarehouse} → ${res.toWarehouse})`, 'success');
      UI.closeModal('transferModal');
      loadWarehouses();
    } catch (err) { UI.toast(err.message, 'error'); }
  });

  document.getElementById('warehouseForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      await API.post('/warehouses', {
        code: document.getElementById('w_code').value.trim().toUpperCase(),
        name: document.getElementById('w_name').value.trim(),
        location: document.getElementById('w_loc').value.trim(),
        capacityUnits: Number(document.getElementById('w_cap').value),
        managerName: document.getElementById('w_mgr').value.trim(),
        active: true
      });
      UI.toast('Warehouse created', 'success');
      UI.closeModal('warehouseModal');
      loadWarehouses();
    } catch (err) { UI.toast(err.message, 'error'); }
  });
});
