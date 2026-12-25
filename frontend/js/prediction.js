let predChart = null;
let featChart = null;

function renderForecastResult(data) {
  document.getElementById('fcTotal').textContent = `${UI.num(Math.round(data.predictedTotalDemand))} units`;
  document.getElementById('fcRange').textContent = `95% CI: ${Math.round(data.confidenceLower)} – ${Math.round(data.confidenceUpper)} units (${data.horizonDays}d)`;
  document.getElementById('fcDaily').textContent = `${Number(data.predictedDailyDemand).toFixed(1)} / day`;
  document.getElementById('fcMetrics').textContent = `RMSE: ${data.rmse} | MAE: ${data.mae} | MAPE: ${data.mape}%`;
  document.getElementById('fcStock').textContent = data.currentStock;
  document.getElementById('fcRop').textContent = data.dynamicRop;
  document.getElementById('fcRecQty').textContent = data.recommendedReorderQty > 0 ? `+${data.recommendedReorderQty}` : '0 (OK)';

  const badge = document.getElementById('fcModelBadge');
  badge.className = `pill ${data.coldStartFallback ? 'pill-warning' : 'pill-success'}`;
  badge.textContent = data.coldStartFallback ? `Cold-Start Fallback` : `Champion: ${data.modelUsed}`;

  const reasonBox = document.getElementById('fcReasonBox');
  reasonBox.className = `alert ${data.lowStockAlert ? 'alert-warning' : 'alert-success'} small mt-3 mb-0`;
  reasonBox.innerHTML = data.reorderDecision
    ? `<b>AI Decision:</b> ${UI.esc(data.reorderDecision.reason)}`
    : `<b>Status:</b> ${data.lowStockAlert ? 'Below Dynamic ROP — Reorder Alert active.' : 'Stock level is healthy relative to predicted demand.'}`;

  // Model Comparison Table
  const cmp = data.modelComparison || [];
  document.getElementById('modelComparisonTable').innerHTML = cmp.map(m => `
    <tr class="${m.selected ? 'table-primary' : ''}">
      <td class="fw-semibold">${UI.esc(m.model_name)}</td>
      <td>${m.mae}</td>
      <td class="fw-bold">${m.rmse}</td>
      <td>${m.mape}%</td>
      <td>${m.r2}</td>
      <td>${m.selected ? '<span class="pill pill-success"><i class="fa-solid fa-trophy"></i> Champion</span>' : '<span class="pill pill-neutral">Evaluated</span>'}</td>
    </tr>
  `).join('');

  // Feature Importance Chart
  const fi = data.featureImportance || {};
  if (featChart) featChart.destroy();
  featChart = new Chart(document.getElementById('featureChart'), {
    type: 'bar',
    data: {
      labels: Object.keys(fi),
      datasets: [{
        label: 'Importance (%)',
        data: Object.values(fi),
        backgroundColor: '#2563eb',
        borderRadius: 6
      }]
    },
    options: {
      indexAxis: 'y',
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: { x: { beginAtZero: true } }
    }
  });

  // Historical + Forecast Chart.js
  const hist = data.historicalSeries || [];
  const fc = data.forecastSeries || [];
  const labels = [...hist.map(h => h.date), ...fc.map(f => f.date)];
  const actualSeries = [...hist.map(h => h.actual_qty), ...fc.map(() => null)];
  const rollSeries = [...hist.map(h => h.rolling_7d), ...fc.map(() => null)];
  const predSeries = [...hist.map(() => null), ...fc.map(f => f.predicted_qty)];
  const upperSeries = [...hist.map(() => null), ...fc.map(f => f.upper_bound)];
  const lowerSeries = [...hist.map(() => null), ...fc.map(f => f.lower_bound)];

  if (predChart) predChart.destroy();
  predChart = new Chart(document.getElementById('predictionChart'), {
    type: 'line',
    data: {
      labels,
      datasets: [
        { label: 'Actual Sales', data: actualSeries, borderColor: '#94a3b8', borderWidth: 1.5, pointRadius: 1.5, tension: 0.2 },
        { label: '7-Day Rolling Mean', data: rollSeries, borderColor: '#2563eb', borderWidth: 2.2, pointRadius: 0, tension: 0.3 },
        { label: `AI Forecast (${data.modelUsed})`, data: predSeries, borderColor: '#059669', borderDash: [6, 4], borderWidth: 2.6, pointRadius: 2, tension: 0.3 },
        { label: 'Upper 95% CI', data: upperSeries, borderColor: 'rgba(16,185,129,0.28)', borderWidth: 1, pointRadius: 0, fill: '+1', backgroundColor: 'rgba(16,185,129,0.12)' },
        { label: 'Lower 95% CI', data: lowerSeries, borderColor: 'rgba(16,185,129,0.28)', borderWidth: 1, pointRadius: 0 }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      interaction: { mode: 'index', intersect: false },
      scales: { y: { beginAtZero: true } }
    }
  });

  // Matplotlib PNG
  const mplPanel = document.getElementById('matplotlibPanel');
  if (data.chartBase64) {
    const uri = `data:image/png;base64,${data.chartBase64}`;
    document.getElementById('matplotlibImg').src = uri;
    document.getElementById('downloadPlotLink').href = uri;
    document.getElementById('downloadPlotLink').download = `forecast-${data.sku}.png`;
    mplPanel.style.display = 'block';
  } else {
    mplPanel.style.display = 'none';
  }
}

async function runSingleForecast() {
  const pid = document.getElementById('fcProduct').value;
  const horizon = document.getElementById('fcHorizon').value;
  const btn = document.getElementById('btnRunForecast');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Training ML Models...';
  try {
    const data = await API.post(`/forecasts/run/${pid}?horizonDays=${horizon}&includeChart=true`, {});
    renderForecastResult(data);
    UI.toast(`Forecast generated using ${data.modelUsed}`, 'success');
  } catch (err) {
    UI.toast(err.message, 'error');
  } finally {
    btn.disabled = false;
    btn.innerHTML = '<i class="fa-solid fa-wand-magic-sparkles me-1"></i> Run Live ML Forecast';
  }
}

async function runBatchAll() {
  const horizon = document.getElementById('fcHorizon').value;
  const btn = document.getElementById('btnBatchForecast');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Running Batch...';
  try {
    const res = await API.post(`/forecasts/run-all?horizonDays=${horizon}`, {});
    UI.toast(`Batch complete: ${res.totalProcessed} SKUs forecasted (${res.alertsTriggered} reorder alerts)`, 'success');
    await runSingleForecast();
  } catch (err) { UI.toast(err.message, 'error'); }
  finally {
    btn.disabled = false;
    btn.innerHTML = '<i class="fa-solid fa-layer-group me-1"></i> Forecast All SKUs';
  }
}

async function runAbcXyz() {
  const tbody = document.getElementById('abcTable');
  tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">Computing ABC-XYZ via Python ML service...</td></tr>';
  try {
    const res = await API.post('/forecasts/abc-xyz', {});
    tbody.innerHTML = (res.items || []).map(i => `
      <tr>
        <td><div class="fw-bold">${UI.esc(i.product_name)}</div><div class="small text-muted">${UI.esc(i.sku)}</div></td>
        <td>${UI.esc(i.category)}</td>
        <td class="fw-semibold">${UI.inr(i.total_revenue)}</td>
        <td>${i.revenue_share_pct}% <span class="text-muted small">(cum ${i.cumulative_revenue_pct}%)</span></td>
        <td>${i.demand_cv}</td>
        <td><span class="pill pill-purple">${UI.esc(i.matrix_segment)}</span></td>
        <td class="small">${UI.esc(i.recommended_policy)}</td>
      </tr>
    `).join('');
    UI.toast('ABC-XYZ classification updated across catalog', 'success');
  } catch (err) { UI.toast(err.message, 'error'); }
}

async function runAnomalies() {
  const tbody = document.getElementById('anomalyTable');
  tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">Running Isolation Forest scan...</td></tr>';
  try {
    const res = await API.get('/forecasts/anomalies');
    const items = res.anomalies || [];
    if (!items.length) {
      tbody.innerHTML = '<tr><td colspan="7" class="text-center text-success py-4">No major demand anomalies detected.</td></tr>';
      return;
    }
    tbody.innerHTML = items.map(a => `
      <tr>
        <td class="fw-semibold">${UI.esc(a.sale_date)}</td>
        <td>${UI.esc(a.product_name)} <span class="text-muted small">(${UI.esc(a.sku)})</span></td>
        <td class="fw-bold">${a.actual_qty}</td>
        <td>${a.expected_qty}</td>
        <td>${a.z_score}σ</td>
        <td><span class="pill ${a.anomaly_type === 'DEMAND_SPIKE' ? 'pill-warning' : 'pill-info'}">${UI.esc(a.anomaly_type)}</span></td>
        <td><span class="pill ${a.severity === 'HIGH' ? 'pill-danger' : 'pill-warning'}">${UI.esc(a.severity)}</span></td>
      </tr>
    `).join('');
    UI.toast(`Scanned ${res.total_scanned_points} sales points — ${items.length} anomalies flagged`, 'success');
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', async () => {
  // Tab switching
  document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      document.querySelectorAll('.tab-pane-custom').forEach(p => p.classList.add('d-none'));
      btn.classList.add('active');
      document.getElementById(btn.dataset.tab).classList.remove('d-none');
    });
  });

  const products = await API.get('/products');
  const sel = document.getElementById('fcProduct');
  sel.innerHTML = products.map(p => `<option value="${p.id}">${UI.esc(p.sku)} — ${UI.esc(p.name)} (Stock: ${p.totalStock})</option>`).join('');

  const urlPid = new URLSearchParams(location.search).get('productId');
  if (urlPid) sel.value = urlPid;

  document.getElementById('btnRunForecast').addEventListener('click', runSingleForecast);
  document.getElementById('btnBatchForecast')?.addEventListener('click', runBatchAll);
  document.getElementById('btnRunAbc')?.addEventListener('click', runAbcXyz);
  document.getElementById('btnRunAnomalies').addEventListener('click', runAnomalies);
});
