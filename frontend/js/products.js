let allProducts = [];
let allSuppliers = [];

async function loadProducts() {
  try {
    const [products, suppliers] = await Promise.all([API.get('/products'), API.get('/suppliers')]);
    allProducts = products;
    allSuppliers = suppliers;

    const cats = [...new Set(products.map(p => p.category))].sort();
    const catSel = document.getElementById('categoryFilter');
    const prevCat = catSel.value;
    catSel.innerHTML = '<option value="">All Categories</option>' + cats.map(c => `<option value="${UI.esc(c)}">${UI.esc(c)}</option>`).join('');
    catSel.value = prevCat;

    document.getElementById('p_supplier').innerHTML = suppliers
      .map(s => `<option value="${s.id}">${UI.esc(s.name)} (${s.leadTimeDays}d lead)</option>`).join('');

    renderProducts();
  } catch (err) {
    UI.toast(err.message, 'error');
  }
}

function renderProducts() {
  const q = document.getElementById('productSearch').value.trim().toLowerCase();
  const cat = document.getElementById('categoryFilter').value;
  const canEdit = Auth.hasRole('ADMIN', 'MANAGER');
  const canDelete = Auth.hasRole('ADMIN');

  const filtered = allProducts.filter(p => {
    const matchQ = !q || p.sku.toLowerCase().includes(q) || p.name.toLowerCase().includes(q)
      || p.category.toLowerCase().includes(q) || p.supplierName.toLowerCase().includes(q);
    const matchC = !cat || p.category === cat;
    return matchQ && matchC;
  });

  const tbody = document.getElementById('productTable');
  if (!filtered.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted py-4">No matching products found.</td></tr>';
    return;
  }

  tbody.innerHTML = filtered.map(p => {
    const marginPct = p.unitPrice > 0 ? Math.round(((p.unitPrice - p.unitCost) / p.unitPrice) * 100) : 0;
    return `
      <tr>
        <td>
          <div class="fw-bold">${UI.esc(p.name)}</div>
          <div class="small text-muted">${UI.esc(p.sku)}</div>
        </td>
        <td><span class="pill pill-neutral">${UI.esc(p.category)}</span></td>
        <td>
          <div class="fw-semibold">${UI.inr(p.unitPrice)}</div>
          <div class="small text-muted">Cost: ${UI.inr(p.unitCost)} (${marginPct}%)</div>
        </td>
        <td>
          <div class="fw-bold ${p.lowStock ? 'text-danger' : 'text-success'}">${p.totalStock}</div>
          <div class="small text-muted">${p.warehouseBreakdown.map(w => `${w.warehouseCode}:${w.availableQty}`).join(' · ')}</div>
        </td>
        <td>
          <div>ROP: <b>${p.dynamicRop}</b></div>
          <div class="small text-muted">Safety: ${p.safetyStock}</div>
        </td>
        <td><span class="pill pill-purple">${UI.esc(p.abcClass)}${UI.esc(p.xyzClass)}</span></td>
        <td>
          <div class="small fw-semibold">${UI.esc(p.supplierName)}</div>
          <div class="small text-muted">Lead: ${p.supplierLeadTimeDays}d</div>
        </td>
        <td>
          <span class="pill ${!p.active ? 'pill-neutral' : (p.lowStock ? 'pill-danger' : 'pill-success')}">
            ${!p.active ? 'Archived' : (p.lowStock ? 'Low Stock' : 'Healthy')}
          </span>
        </td>
        <td class="text-nowrap">
          <a href="demand-prediction.html?productId=${p.id}" class="btn btn-sm btn-outline-primary" title="AI Forecast"><i class="fa-solid fa-brain"></i></a>
          ${canEdit ? `<button class="btn btn-sm btn-outline-secondary" onclick="openEditProduct(${p.id})" title="Edit"><i class="fa-solid fa-pen"></i></button>` : ''}
          ${canDelete && p.active ? `<button class="btn btn-sm btn-outline-danger" onclick="archiveProduct(${p.id})" title="Archive"><i class="fa-solid fa-box-archive"></i></button>` : ''}
        </td>
      </tr>
    `;
  }).join('');
}

function openAddProduct() {
  document.getElementById('productModalTitle').textContent = 'Add New Product';
  document.getElementById('productForm').reset();
  document.getElementById('p_edit_id').value = '';
  document.getElementById('p_sku').disabled = false;
  document.getElementById('initQtyWrap').style.display = 'block';
  UI.openModal('productModal');
}

function openEditProduct(id) {
  const p = allProducts.find(x => x.id === id);
  if (!p) return;
  document.getElementById('productModalTitle').textContent = `Edit ${p.sku}`;
  document.getElementById('p_edit_id').value = p.id;
  document.getElementById('p_sku').value = p.sku;
  document.getElementById('p_sku').disabled = true;
  document.getElementById('p_name').value = p.name;
  document.getElementById('p_category').value = p.category;
  document.getElementById('p_supplier').value = p.supplierId;
  document.getElementById('p_cost').value = p.unitCost;
  document.getElementById('p_price').value = p.unitPrice;
  document.getElementById('p_rop').value = p.reorderLevel;
  document.getElementById('p_safety').value = p.safetyStock;
  document.getElementById('p_review').value = p.reviewPeriodDays;
  document.getElementById('p_desc').value = p.description || '';
  document.getElementById('initQtyWrap').style.display = 'none';
  UI.openModal('productModal');
}

async function archiveProduct(id) {
  if (!confirm('Archive this product from active catalog?')) return;
  try {
    await API.del(`/products/${id}`);
    UI.toast('Product archived', 'success');
    loadProducts();
  } catch (err) { UI.toast(err.message, 'error'); }
}

document.addEventListener('DOMContentLoaded', () => {
  loadProducts();
  document.getElementById('productSearch').addEventListener('input', renderProducts);
  document.getElementById('categoryFilter').addEventListener('change', renderProducts);
  document.getElementById('btnAddProduct')?.addEventListener('click', openAddProduct);

  document.getElementById('productForm').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const editId = document.getElementById('p_edit_id').value;
    const payload = {
      sku: document.getElementById('p_sku').value.trim(),
      name: document.getElementById('p_name').value.trim(),
      category: document.getElementById('p_category').value.trim(),
      supplierId: Number(document.getElementById('p_supplier').value),
      unitCost: Number(document.getElementById('p_cost').value),
      unitPrice: Number(document.getElementById('p_price').value),
      reorderLevel: Number(document.getElementById('p_rop').value),
      safetyStock: Number(document.getElementById('p_safety').value),
      reviewPeriodDays: Number(document.getElementById('p_review').value),
      description: document.getElementById('p_desc').value.trim(),
      initialQuantity: Number(document.getElementById('p_init_qty').value || 0)
    };
    try {
      if (editId) {
        await API.put(`/products/${editId}`, payload);
        UI.toast('Product updated successfully', 'success');
      } else {
        await API.post('/products', payload);
        UI.toast('Product created successfully', 'success');
      }
      UI.closeModal('productModal');
      loadProducts();
    } catch (err) {
      UI.toast(err.message, 'error');
    }
  });
});
