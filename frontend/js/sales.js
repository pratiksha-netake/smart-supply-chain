async function loadSalesMeta() {
  const [products, warehouses] = await Promise.all([API.get('/products'), API.get('/warehouses')]);
  document.getElementById('sale_product').innerHTML = products
    .map(p => `<option value="${p.id}">${UI.esc(p.sku)} — ${UI.esc(p.name)} (${UI.inr(p.unitPrice)} | Stock: ${p.totalStock})</option>`).join('');
  document.getElementById('sale_warehouse').innerHTML = warehouses
    .map(w => `<option value="${w.id}">${UI.esc(w.code)} — ${UI.esc(w.name)}</option>`).join('');
  document.getElementById('sale_date').value = new Date().toISOString().slice(0, 10);
}

async function loadSales() {
  try {
    const q = document.getElementById('salesSearch').value.trim();
    const rows = await API.get(`/sales${q ? '?q=' + encodeURIComponent(q) : ''}`);
    const totalRev = rows.reduce((s, r) => s + Number(r.totalAmount || 0), 0);
    const totalUnits = rows.reduce((s, r) => s + Number(r.quantitySold || 0), 0);

    document.getElementById('salesRevenue').textContent = UI.inr(totalRev);
    document.getElementById('salesUnits').textContent = UI.num(totalUnits);
    document.getElementById('salesCount').textContent = UI.num(rows.length);

    document.getElementById('salesTable').innerHTML = rows.map(s => `
      <tr>
        <td class="fw-semibold">${UI.esc(s.saleCode)}</td>
        <td>${UI.esc(s.productName)} <span class="text-muted small">(${UI.esc(s.sku)})</span></td>
        <td><span class="pill pill-neutral">${UI.esc(s.warehouseCode)}</span></td>
        <td><span class="pill pill-info">${UI.esc(s.channel)}</span></td>
        <td>${UI.esc(s.saleDate)}</td>
        <td class="fw-semibold">${s.quantitySold}</td>
        <td class="fw-bold">${UI.inr(s.totalAmount)}</td>
      </tr>
    `).join('');
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', async () => {
  await loadSalesMeta();
  await loadSales();

  document.getElementById('salesSearch').addEventListener('input', loadSales);

  document.getElementById('salesForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    try {
      const res = await API.post('/sales', {
        productId: Number(document.getElementById('sale_product').value),
        warehouseId: Number(document.getElementById('sale_warehouse').value),
        quantitySold: Number(document.getElementById('sale_qty').value),
        saleDate: document.getElementById('sale_date').value,
        channel: document.getElementById('sale_channel').value
      });
      UI.toast(`Sale ${res.saleCode} recorded! Remaining hub stock: ${res.remainingWarehouseStock}`, 'success');
      await loadSalesMeta();
      await loadSales();
    } catch (err) { UI.toast(err.message, 'error'); }
  });

  document.getElementById('csvForm')?.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const file = document.getElementById('csvFile').files[0];
    if (!file) return;
    const btn = document.getElementById('csvBtn');
    btn.disabled = true;
    btn.textContent = 'Ingesting CSV...';
    try {
      const fd = new FormData();
      fd.append('file', file);
      const res = await API.upload('/sales/import-csv', fd);
      document.getElementById('csvResult').innerHTML = `<span class="text-success fw-semibold">Imported ${res.importedRows} rows (${res.skippedRows} skipped).</span>`;
      UI.toast(`Imported ${res.importedRows} historical sales rows`, 'success');
      loadSales();
    } catch (err) {
      document.getElementById('csvResult').innerHTML = `<span class="text-danger">${UI.esc(err.message)}</span>`;
      UI.toast(err.message, 'error');
    } finally {
      btn.disabled = false;
      btn.innerHTML = '<i class="fa-solid fa-file-arrow-up me-1"></i> Upload &amp; Ingest Historical CSV';
    }
  });
});
