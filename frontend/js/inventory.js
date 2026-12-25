let invRows = [];

async function initInventoryMeta() {
  const [warehouses, products] = await Promise.all([API.get('/warehouses'), API.get('/products')]);
  const whFilter = document.getElementById('whFilter');
  whFilter.innerHTML = '<option value="">All Warehouses</option>' + warehouses.map(w => `<option value="${w.id}">${UI.esc(w.code)} — ${UI.esc(w.name)}</option>`).join('');
  document.getElementById('adj_warehouse').innerHTML = warehouses.map(w => `<option value="${w.id}">${UI.esc(w.code)} — ${UI.esc(w.name)}</option>`).join('');
  document.getElementById('adj_product').innerHTML = products.map(p => `<option value="${p.id}">${UI.esc(p.sku)} — ${UI.esc(p.name)}</option>`).join('');
}

async function loadInventory() {
  try {
    const wh = document.getElementById('whFilter').value;
    const st = document.getElementById('statusFilter').value;
    const params = new URLSearchParams();
    if (wh) params.set('warehouseId', wh);
    if (st) params.set('filter', st);
    invRows = await API.get(`/inventory?${params.toString()}`);
    renderInventory();
  } catch (err) { UI.toast(err.message, 'error'); }
}

function renderInventory() {
  const q = document.getElementById('invSearch').value.trim().toLowerCase();
  const filtered = invRows.filter(r => !q
    || r.sku.toLowerCase().includes(q)
    || r.productName.toLowerCase().includes(q)
    || r.warehouseCode.toLowerCase().includes(q));

  document.getElementById('invCount').textContent = filtered.length;
  document.getElementById('invHealthy').textContent = filtered.filter(r => !r.lowStock).length;
  document.getElementById('invLow').textContent = filtered.filter(r => r.lowStock).length;
  document.getElementById('invUnits').textContent = UI.num(filtered.reduce((s, r) => s + r.availableQty, 0));

  const tbody = document.getElementById('inventoryTable');
  if (!filtered.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted py-4">No matching stock positions.</td></tr>';
    return;
  }

  tbody.innerHTML = filtered.map(r => `
    <tr>
      <td><div class="fw-bold">${UI.esc(r.productName)}</div><div class="small text-muted">${UI.esc(r.sku)} · ${UI.esc(r.category)}</div></td>
      <td><span class="pill pill-neutral">${UI.esc(r.warehouseCode)}</span></td>
      <td class="fw-bold">${r.availableQty}</td>
      <td>${r.totalProductQty}</td>
      <td>${r.dynamicRop}</td>
      <td class="fw-semibold ${r.buffer < 0 ? 'text-danger' : 'text-success'}">${r.buffer >= 0 ? '+' : ''}${r.buffer}</td>
      <td><span class="pill pill-purple">${UI.esc(r.abcXyz)}</span></td>
      <td><span class="pill ${r.lowStock ? 'pill-danger' : 'pill-success'}">${r.lowStock ? 'Low Stock' : 'Healthy'}</span></td>
      <td><button class="btn btn-sm btn-outline-primary" onclick="openAdjustModal(${r.productId}, ${r.warehouseId})"><i class="fa-solid fa-plus-minus"></i> Adjust</button></td>
    </tr>
  `).join('');
}

function openAdjustModal(pid, wid) {
  if (pid) document.getElementById('adj_product').value = pid;
  if (wid) document.getElementById('adj_warehouse').value = wid;
  UI.openModal('adjustModal');
}

document.addEventListener('DOMContentLoaded', async () => {
  await initInventoryMeta();
  await loadInventory();
  document.getElementById('invSearch').addEventListener('input', renderInventory);
  document.getElementById('whFilter').addEventListener('change', loadInventory);
  document.getElementById('statusFilter').addEventListener('change', loadInventory);

  document.getElementById('adjustForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      const res = await API.post('/inventory/adjust', {
        productId: Number(document.getElementById('adj_product').value),
        warehouseId: Number(document.getElementById('adj_warehouse').value),
        movementType: document.getElementById('adj_type').value,
        quantityDelta: Number(document.getElementById('adj_delta').value),
        notes: document.getElementById('adj_notes').value.trim()
      });
      UI.toast(`Stock updated (${res.referenceCode}) — New balance: ${res.newBalance}`, 'success');
      UI.closeModal('adjustModal');
      loadInventory();
    } catch (err) { UI.toast(err.message, 'error'); }
  });
});
