document.addEventListener('DOMContentLoaded', async () => {
  try {
    const data = await API.get('/dashboard/summary');

    document.getElementById('kpiProducts').textContent = UI.num(data.totalProducts);
    document.getElementById('kpiWarehouses').textContent = `${data.totalWarehouses} active warehouses`;
    document.getElementById('kpiValuation').textContent = UI.inr(data.inventoryValuation);
    document.getElementById('kpiStockUnits').textContent = `${UI.num(data.currentStockUnits)} units on hand`;
    document.getElementById('kpiLowStock').textContent = UI.num(data.lowStockCount);
    document.getElementById('kpiPendingAlerts').textContent = `${data.pendingAlertsCount} pending reorder alerts`;
    document.getElementById('kpiRevenue').textContent = UI.inr(data.sixMonthRevenue);
    document.getElementById('kpiUnitsSold').textContent = `${UI.num(data.sixMonthUnitsSold)} units sold`;
    document.getElementById('kpiSuppliers').textContent = UI.num(data.totalSuppliers);
    document.getElementById('kpiOpenPos').textContent = `${data.openPurchaseOrdersCount} open purchase orders`;

    const mlUp = data.mlHealth && data.mlHealth.status === 'UP';
    const mlBadge = document.getElementById('mlHealthBadge');
    mlBadge.className = `pill ${mlUp ? 'pill-success' : 'pill-warning'}`;
    mlBadge.innerHTML = mlUp
      ? `<i class="fa-solid fa-circle-check"></i> Python ML Engine UP (${data.mlHealth.xgboost_enabled ? 'XGBoost + Sklearn' : 'Sklearn'})`
      : `<i class="fa-solid fa-triangle-exclamation"></i> Python ML Offline`;
    const sideEl = document.getElementById('mlStatusSide');
    if (sideEl) sideEl.textContent = mlUp ? 'AI Engine Connected (Port 8001)' : 'Start ml-service-python on :8001';

    const pct = data.forecastReadinessPct || 0;
    document.getElementById('forecastCoverageText').textContent = `${pct}% (${data.forecastedProductsCount}/${data.totalProducts} SKUs)`;
    document.getElementById('forecastCoverageBar').style.width = `${pct}%`;

    // Monthly Sales Chart
    new Chart(document.getElementById('salesChart'), {
      type: 'line',
      data: {
        labels: data.monthlySales.labels,
        datasets: [{
          label: 'Revenue (₹)',
          data: data.monthlySales.revenues,
          borderColor: '#2563eb',
          backgroundColor: 'rgba(37,99,235,0.12)',
          borderWidth: 2.5,
          fill: true,
          tension: 0.35
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true } }
      }
    });

    // Stock Health Doughnut
    new Chart(document.getElementById('stockChart'), {
      type: 'doughnut',
      data: {
        labels: ['Healthy Stock', 'Low Stock', 'Out of Stock'],
        datasets: [{
          data: [data.healthyStockCount, Math.max(0, data.lowStockCount - data.outOfStockCount), data.outOfStockCount],
          backgroundColor: ['#10b981', '#f59e0b', '#ef4444'],
          borderWidth: 0
        }]
      },
      options: { responsive: true, maintainAspectRatio: false, cutout: '66%' }
    });

    // Category Revenue Bar
    const catKeys = Object.keys(data.categoryRevenue || {});
    const catVals = Object.values(data.categoryRevenue || {});
    new Chart(document.getElementById('categoryChart'), {
      type: 'bar',
      data: {
        labels: catKeys,
        datasets: [{
          label: 'Revenue (₹)',
          data: catVals,
          backgroundColor: ['#2563eb', '#0891b2', '#7c3aed', '#059669', '#d97706', '#dc2626'],
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true } }
      }
    });

    // Low Stock Table
    const lowBody = document.getElementById('lowStockTable');
    if (!data.lowStockItems.length) {
      lowBody.innerHTML = '<tr><td colspan="5" class="text-center text-success py-4"><i class="fa-solid fa-check-circle me-1"></i>All SKUs are above reorder thresholds!</td></tr>';
    } else {
      lowBody.innerHTML = data.lowStockItems.slice(0, 8).map(item => `
        <tr>
          <td><div class="fw-semibold">${UI.esc(item.name)}</div><div class="small text-muted">${UI.esc(item.sku)}</div></td>
          <td class="fw-bold text-danger">${item.availableQty}</td>
          <td>${item.dynamicRop}</td>
          <td class="small">${UI.esc(item.supplierName)}</td>
          <td><span class="pill ${item.availableQty === 0 ? 'pill-danger' : 'pill-warning'}">${item.availableQty === 0 ? 'Out of Stock' : 'Reorder Needed'}</span></td>
        </tr>
      `).join('');
    }

    // Recent Activity Table
    const actBody = document.getElementById('activityTable');
    actBody.innerHTML = data.recentActivity.map(s => `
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
  } catch (err) {
    UI.toast(err.message, 'error');
  }
});
