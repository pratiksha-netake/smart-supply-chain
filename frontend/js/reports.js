async function exportCsv(type) {
  try {
    await API.downloadCsv(`/reports/export/${type}.csv`, `smartsupply-${type}-report.csv`);
    UI.toast(`Downloaded ${type} CSV report`, 'success');
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', async () => {
  try {
    const [summary, products] = await Promise.all([
      API.get('/dashboard/summary'),
      API.get('/products')
    ]);

    document.getElementById('rptValuation').textContent = UI.inr(summary.inventoryValuation);
    document.getElementById('rptRevenue').textContent = UI.inr(summary.sixMonthRevenue);
    document.getElementById('rptForecasts').textContent = summary.forecastedProductsCount;
    document.getElementById('rptAlerts').textContent = summary.pendingAlertsCount;

    document.getElementById('rptInventoryTable').innerHTML = products.map(p => `
      <tr>
        <td class="fw-semibold">${UI.esc(p.sku)}</td>
        <td>${UI.esc(p.name)}</td>
        <td>${UI.esc(p.category)}</td>
        <td class="fw-bold ${p.lowStock ? 'text-danger' : ''}">${p.totalStock}</td>
        <td>${p.dynamicRop}</td>
        <td>${UI.inr(p.unitCost)}</td>
        <td class="fw-semibold">${UI.inr(p.inventoryValue)}</td>
        <td><span class="pill pill-purple">${UI.esc(p.abcClass)}${UI.esc(p.xyzClass)}</span></td>
        <td><span class="pill ${p.lowStock ? 'pill-danger' : 'pill-success'}">${p.lowStock ? 'Low Stock' : 'Healthy'}</span></td>
      </tr>
    `).join('');

    if (Auth.hasRole('ADMIN', 'MANAGER')) {
      const logs = await API.get('/audit-logs');
      document.getElementById('auditTable').innerHTML = logs.slice(0, 50).map(l => `
        <tr>
          <td class="small text-muted text-nowrap">${String(l.createdAt || '').replace('T', ' ').slice(0, 19)}</td>
          <td class="small fw-semibold">${UI.esc(l.actorEmail)}</td>
          <td><span class="pill pill-info">${UI.esc(l.actorRole)}</span></td>
          <td class="fw-semibold small">${UI.esc(l.action)}</td>
          <td class="small">${UI.esc(l.entityType)} #${UI.esc(l.entityId || '')}</td>
          <td class="small">${UI.esc(l.details || '')}</td>
        </tr>
      `).join('');
    }
  } catch (err) { UI.toast(err.message, 'error'); }
});
