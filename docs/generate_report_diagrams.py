"""
Generates publication-quality 300-DPI PNG diagrams for the Final Year Project Report:
  1. fig_1_system_workflow.png        - End-to-End System Operational Workflow
  2. fig_2_ml_forecasting_pipeline.png - AI/ML Demand Forecasting & Smart Reorder Pipeline
  3. fig_3_aligned_enterprise_erd.png - Aligned 12-Table Enterprise ERD
"""
from __future__ import annotations

import shutil
from pathlib import Path
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, Polygon

OUT_DIR = Path(r"C:\Users\MAITHILI\.gemini\antigravity\scratch\smart-supply-chain\docs\diagrams")
ART_DIR = Path(r"C:\Users\MAITHILI\.gemini\antigravity\brain\58cf179b-cf1a-494e-b4cb-bd47518fac80")
OUT_DIR.mkdir(parents=True, exist_ok=True)


def draw_box(ax, x, y, w, h, title, subtitle="", fc="#eff6ff", ec="#2563eb",
             title_color="#0f172a", sub_color="#334155", title_size=9.4, sub_size=7.7, lw=1.6):
    box = FancyBboxPatch(
        (x, y), w, h,
        boxstyle="round,pad=0.002,rounding_size=0.015",
        facecolor=fc, edgecolor=ec, linewidth=lw, zorder=3
    )
    ax.add_patch(box)
    if subtitle:
        ax.text(x + w / 2, y + h * 0.69, title, ha="center", va="center",
                fontsize=title_size, fontweight="bold", color=title_color, zorder=4)
        ax.text(x + w / 2, y + h * 0.30, subtitle, ha="center", va="center",
                fontsize=sub_size, color=sub_color, zorder=4, linespacing=1.25)
    else:
        ax.text(x + w / 2, y + h / 2, title, ha="center", va="center",
                fontsize=title_size, fontweight="bold", color=title_color, zorder=4)


def draw_diamond(ax, cx, cy, w, h, label, fc="#fef3c7", ec="#d97706", fontsize=8.6):
    pts = [(cx, cy + h / 2), (cx + w / 2, cy), (cx, cy - h / 2), (cx - w / 2, cy)]
    poly = Polygon(pts, closed=True, facecolor=fc, edgecolor=ec, linewidth=1.8, zorder=3)
    ax.add_patch(poly)
    ax.text(cx, cy, label, ha="center", va="center", fontsize=fontsize, fontweight="bold", color="#92400e", zorder=4)


def arrow(ax, x1, y1, x2, y2, label="", lx=None, ly=None, color="#334155", rad=0.0, lw=1.6, ls="-"):
    ax.annotate(
        "", xy=(x2, y2), xytext=(x1, y1),
        arrowprops=dict(arrowstyle="-|>,head_width=0.36,head_length=0.58",
                        color=color, lw=lw, linestyle=ls,
                        shrinkA=2, shrinkB=2,
                        connectionstyle=f"arc3,rad={rad}"),
        zorder=6
    )
    if label:
        tx = lx if lx is not None else (x1 + x2) / 2
        ty = ly if ly is not None else (y1 + y2) / 2
        ax.text(tx, ty, label, ha="center", va="center", fontsize=7.6, fontweight="bold",
                color=color, bbox=dict(boxstyle="round,pad=0.18", fc="#ffffff", ec="none", alpha=0.95), zorder=7)


def poly_arrow(ax, pts, color="#334155", lw=1.6, ls="-"):
    """Draw clean orthogonal polyline ending in an arrowhead."""
    xs = [p[0] for p in pts[:-1]]
    ys = [p[1] for p in pts[:-1]]
    ax.plot(xs, ys, color=color, lw=lw, linestyle=ls, solid_joinstyle="round", zorder=5)
    x_prev, y_prev = pts[-2]
    x_end, y_end = pts[-1]
    ax.annotate(
        "", xy=(x_end, y_end), xytext=(x_prev, y_prev),
        arrowprops=dict(arrowstyle="-|>,head_width=0.36,head_length=0.58",
                        color=color, lw=lw, linestyle=ls, shrinkA=0, shrinkB=2),
        zorder=6
    )


def make_system_workflow():
    fig, ax = plt.subplots(figsize=(13.8, 9.4), dpi=300)
    ax.set_xlim(0, 1)
    ax.set_ylim(0, 1)
    ax.axis("off")
    fig.patch.set_facecolor("#ffffff")

    ax.text(0.515, 0.968, "AI-Powered Smart Supply Chain & Inventory Management System",
            ha="center", va="center", fontsize=14.5, fontweight="bold", color="#0f172a")
    ax.text(0.515, 0.938, "End-to-End Enterprise Operational Workflow (Java Spring Boot 3  |  MySQL 8.0  |  Python FastAPI ML  |  Bootstrap 5 + Chart.js)",
            ha="center", va="center", fontsize=9.1, color="#475569")

    # Row 1
    draw_box(ax, 0.06, 0.81, 0.25, 0.088, "1. Role-Based Login",
             "Admin  |  Inventory Manager  |  Staff\nHTML5 / Bootstrap 5 Web Portal",
             fc="#eff6ff", ec="#2563eb")
    draw_box(ax, 0.375, 0.81, 0.26, 0.088, "2. JWT & RBAC Security Gate",
             "Spring Security + BCrypt Verification\nStateless JWT Token & @PreAuthorize",
             fc="#eef2ff", ec="#4f46e5")
    draw_box(ax, 0.70, 0.81, 0.26, 0.088, "3. Master Data & Catalog",
             "Warehouses, Suppliers (SLA Lead Time)\nSKUs, Cost/Price, Reorder & Safety Stock",
             fc="#f0f9ff", ec="#0284c7")

    arrow(ax, 0.31, 0.854, 0.375, 0.854)
    arrow(ax, 0.635, 0.854, 0.70, 0.854)

    # Row 2
    draw_box(ax, 0.06, 0.635, 0.27, 0.098, "4A. Sales & Bulk CSV Ingestion",
             "Live POS Sales Deduction + Bulk Historical\nCSV Upload (/api/v1/sales/import-csv)",
             fc="#ecfdf5", ec="#059669")
    draw_box(ax, 0.38, 0.635, 0.26, 0.098, "4B. Multi-Warehouse Ops",
             "Atomic Inter-Warehouse Stock Transfers\n& Physical Audit Stock Adjustments",
             fc="#ecfdf5", ec="#059669")
    draw_box(ax, 0.70, 0.635, 0.26, 0.098, "5. MySQL 8.0 ACID Persistence",
             "Optimistic Locking (@Version) on Inventory\nImmutable Stock Ledger & Audit Logs",
             fc="#f8fafc", ec="#334155")

    arrow(ax, 0.505, 0.81, 0.195, 0.733)
    arrow(ax, 0.505, 0.81, 0.51, 0.733)
    arrow(ax, 0.83, 0.81, 0.83, 0.733)
    arrow(ax, 0.33, 0.684, 0.38, 0.684)
    arrow(ax, 0.64, 0.684, 0.70, 0.684)

    # Row 3: Python ML Microservice Frame
    ml_frame = FancyBboxPatch((0.06, 0.43), 0.90, 0.15, boxstyle="round,pad=0.005,rounding_size=0.015",
                              facecolor="#faf5ff", edgecolor="#7c3aed", linewidth=1.4, linestyle="--", zorder=1)
    ax.add_patch(ml_frame)
    ax.text(0.51, 0.562, "6. Decoupled Python FastAPI AI/ML Microservice (Port 8001)",
            ha="center", va="center", fontsize=9.8, fontweight="bold", color="#5b21b6", zorder=2)

    draw_box(ax, 0.08, 0.448, 0.26, 0.092, "A. Multi-Model Demand Forecast",
             "Ridge, Random Forest, GBR & XGBoost\nChronological Split + Cold-Start Fallback",
             fc="#ffffff", ec="#7c3aed")
    draw_box(ax, 0.38, 0.448, 0.26, 0.092, "B. Dynamic Safety Stock & ROP",
             "ROP = ceil(D_avg * L + S_safety)\nQ_reorder = max(0, D_avg*(L+R)+S-Stock)",
             fc="#ffffff", ec="#7c3aed")
    draw_box(ax, 0.68, 0.448, 0.26, 0.092, "C. Advanced Supply Analytics",
             "ABC-XYZ Revenue-Volatility Matrix &\nIsolation Forest Anomaly Detection",
             fc="#ffffff", ec="#7c3aed")

    arrow(ax, 0.83, 0.635, 0.83, 0.58, label="Historical Sales", lx=0.90, ly=0.608)
    arrow(ax, 0.34, 0.494, 0.38, 0.494, color="#7c3aed")

    # Row 4: Decision Diamond & Alert / Healthy branches
    draw_diamond(ax, 0.51, 0.312, 0.22, 0.105, "Current Stock\n<= Dynamic ROP?")
    arrow(ax, 0.51, 0.448, 0.51, 0.365)

    draw_box(ax, 0.06, 0.262, 0.27, 0.10, "7A. Automated Reorder Alert",
             "Priority CRITICAL / HIGH Alert Saved\nReal-Time Dashboard Notification Badge",
             fc="#fef2f2", ec="#dc2626")
    draw_box(ax, 0.06, 0.078, 0.27, 0.112, "8. Closed-Loop PO & GRN",
             "1-Click Alert -> Supplier Purchase Order\nGoods Receipt (GRN) Credits Stock,\nResolves Alert & Updates Supplier SLA",
             fc="#fff7ed", ec="#ea580c")

    arrow(ax, 0.40, 0.312, 0.33, 0.312, label="YES", lx=0.365, ly=0.336, color="#dc2626")
    arrow(ax, 0.195, 0.262, 0.195, 0.19, label="Manager Action", lx=0.275, ly=0.226, color="#ea580c")

    # Clean orthogonal replenishment feedback lane on far left
    poly_arrow(ax, [(0.06, 0.134), (0.025, 0.134), (0.025, 0.684), (0.06, 0.684)], color="#059669", lw=1.5, ls="--")
    ax.text(0.012, 0.41, "Stock Replenished (GRN Feedback)", ha="center", va="center",
            fontsize=7.6, fontweight="bold", color="#059669", rotation=90)

    draw_box(ax, 0.69, 0.262, 0.27, 0.10, "7B. Healthy Stock Confirmed",
             "Buffer Maintained; Any Stale Pending\nReorder Alerts Auto-Resolved",
             fc="#ecfdf5", ec="#059669")
    draw_box(ax, 0.40, 0.078, 0.56, 0.112, "9. Executive Analytics Dashboard, Reports & Audit Governance",
             "Interactive Chart.js KPIs  |  High-DPI Matplotlib Forecast Plots  |  Explainable AI Drivers\nDownloadable CSV & Printable PDF Reports  |  Immutable Admin/Manager Audit Trail",
             fc="#eff6ff", ec="#1d4ed8")

    arrow(ax, 0.62, 0.312, 0.69, 0.312, label="NO", lx=0.655, ly=0.336, color="#059669")
    arrow(ax, 0.825, 0.262, 0.825, 0.19)
    # Clean orthogonal line from 6C Analytics down right margin to Executive Dashboard
    poly_arrow(ax, [(0.94, 0.494), (0.98, 0.494), (0.98, 0.134), (0.96, 0.134)], color="#7c3aed", lw=1.4, ls="--")
    arrow(ax, 0.33, 0.134, 0.40, 0.134)

    ax.text(0.515, 0.025, "Fig 1. End-to-End Operational Workflow of the AI-Powered Smart Supply Chain & Inventory Management System",
            ha="center", va="center", fontsize=9.2, style="italic", color="#334155")

    out_path = OUT_DIR / "fig_1_system_workflow.png"
    fig.savefig(out_path, dpi=300, bbox_inches="tight", pad_inches=0.16)
    plt.close(fig)
    shutil.copy2(out_path, ART_DIR / out_path.name)
    return out_path


def make_ml_pipeline():
    fig, ax = plt.subplots(figsize=(13.8, 7.2), dpi=300)
    ax.set_xlim(0, 1)
    ax.set_ylim(0, 1)
    ax.axis("off")
    fig.patch.set_facecolor("#ffffff")

    ax.text(0.5, 0.958, "AI/ML Demand Forecasting & Smart Reorder Recommendation Pipeline",
            ha="center", va="center", fontsize=14, fontweight="bold", color="#0f172a")
    ax.text(0.5, 0.920, "Python FastAPI Microservice (Pandas  |  NumPy  |  Scikit-learn  |  XGBoost  |  Matplotlib)",
            ha="center", va="center", fontsize=9.1, color="#475569")

    # Top Row
    draw_box(ax, 0.03, 0.71, 0.195, 0.145, "1. Data Extraction",
             "Daily SKU Sales Series,\nCurrent Stock, Supplier\nLead Time (L) & Review (R)",
             fc="#f8fafc", ec="#334155")
    draw_box(ax, 0.275, 0.71, 0.215, 0.145, "2. Data Preprocessing",
             "Continuous Daily Reindex,\nMissing-Date Zero Fill,\nIQR Outlier Winsorization",
             fc="#eff6ff", ec="#2563eb")
    draw_diamond(ax, 0.605, 0.782, 0.155, 0.142, "History >=\n28 Days?")
    draw_box(ax, 0.755, 0.71, 0.21, 0.145, "Cold-Start Fallback",
             "Category Velocity Prior +\nBayesian Shrinkage Blend\n(Solves Sec 5.3 Limitation)",
             fc="#fef3c7", ec="#d97706")

    arrow(ax, 0.225, 0.782, 0.275, 0.782)
    arrow(ax, 0.49, 0.782, 0.528, 0.782)
    arrow(ax, 0.683, 0.782, 0.755, 0.782, label="NO (<28d)", lx=0.718, ly=0.818, color="#d97706")

    # Middle Row
    draw_box(ax, 0.03, 0.40, 0.205, 0.17, "3. Feature Engineering",
             "Lags: D(t-1), D(t-7), D(t-14)\n7d & 14d Rolling Mean / Std\nDay-of-Week, Weekend,\nSin/Cos Day-of-Year, Trend",
             fc="#eef2ff", ec="#4f46e5")
    draw_box(ax, 0.28, 0.40, 0.195, 0.17, "4. Chronological Split",
             "Strict 80% Train / 20% Val\nTime-Ordered Evaluation\n(Zero Temporal Leakage)",
             fc="#eef2ff", ec="#4f46e5")
    draw_box(ax, 0.52, 0.40, 0.225, 0.17, "5. Multi-Model Tournament",
             "• Ridge Linear Regression\n• Random Forest Regressor\n• Gradient Boosting (GBR)\n• XGBoost Regressor",
             fc="#faf5ff", ec="#7c3aed")
    draw_box(ax, 0.79, 0.40, 0.175, 0.17, "6. Champion Model",
             "Select Lowest RMSE\nLog MAE, RMSE,\nMAPE, R2 & XAI\nFeature Drivers",
             fc="#faf5ff", ec="#7c3aed")

    # Clean orthogonal lane from Diamond YES -> Feature Engineering
    poly_arrow(ax, [(0.605, 0.711), (0.605, 0.635), (0.132, 0.635), (0.132, 0.57)], color="#2563eb", lw=1.6)
    ax.text(0.37, 0.635, "YES (>= 28 Days — Full Supervised ML Pipeline)",
            ha="center", va="center", fontsize=8.1, fontweight="bold", color="#1d4ed8",
            bbox=dict(boxstyle="round,pad=0.22", fc="#eff6ff", ec="#93c5fd"), zorder=7)

    arrow(ax, 0.235, 0.485, 0.28, 0.485)
    arrow(ax, 0.475, 0.485, 0.52, 0.485)
    arrow(ax, 0.745, 0.485, 0.79, 0.485)

    # Bottom Row
    draw_box(ax, 0.03, 0.10, 0.265, 0.165, "7. Multi-Step Forecast & 95% CI",
             "Refit Champion on 100% History\nAutoregressive Horizon (14–90 Days)\nPredict Daily Velocity (D_hat_avg)",
             fc="#ecfdf5", ec="#059669")
    draw_box(ax, 0.345, 0.10, 0.315, 0.165, "8. Dynamic ROP & Reorder Math",
             "S_safety = max(Base, ceil(1.645 * sigma * sqrt(L)))\nROP = ceil(D_hat_avg * L + S_safety)\nQ_reorder = max(0, ceil(D_hat_avg*(L+R)+S_safety-Stock))",
             fc="#fff7ed", ec="#ea580c", sub_size=7.3)
    draw_box(ax, 0.71, 0.10, 0.255, 0.165, "9. Persist, Alert & Visualize",
             "Save DemandForecast to MySQL\nAuto-Trigger Priority ReorderAlert\nMatplotlib PNG + Chart.js Dashboard",
             fc="#eff6ff", ec="#1d4ed8")

    # Clean orthogonal lane from Champion -> Step 7
    poly_arrow(ax, [(0.878, 0.40), (0.878, 0.335), (0.162, 0.335), (0.162, 0.265)], color="#059669", lw=1.6)
    # Clean orthogonal lane from Cold-Start -> far right margin -> Step 8
    poly_arrow(ax, [(0.965, 0.782), (0.988, 0.782), (0.988, 0.305), (0.502, 0.305), (0.502, 0.265)], color="#d97706", lw=1.5, ls="--")

    arrow(ax, 0.295, 0.182, 0.345, 0.182)
    arrow(ax, 0.66, 0.182, 0.71, 0.182)

    ax.text(0.5, 0.032, "Fig 2. Python AI/ML Demand Forecasting, Cold-Start Fallback & Dynamic Replenishment Pipeline",
            ha="center", va="center", fontsize=9.2, style="italic", color="#334155")

    out_path = OUT_DIR / "fig_2_ml_forecasting_pipeline.png"
    fig.savefig(out_path, dpi=300, bbox_inches="tight", pad_inches=0.16)
    plt.close(fig)
    shutil.copy2(out_path, ART_DIR / out_path.name)
    return out_path


def draw_entity(ax, x, y, w, h, name, fields, header_fc="#1e3a8a", ec="#1e40af"):
    body = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.002,rounding_size=0.008",
                          facecolor="#ffffff", edgecolor=ec, linewidth=1.3, zorder=3)
    ax.add_patch(body)
    hh = 0.034
    hdr = FancyBboxPatch((x, y + h - hh), w, hh, boxstyle="round,pad=0.002,rounding_size=0.008",
                         facecolor=header_fc, edgecolor=ec, linewidth=1.3, zorder=4)
    ax.add_patch(hdr)
    ax.text(x + w / 2, y + h - hh / 2, name, ha="center", va="center",
            fontsize=8.2, fontweight="bold", color="#ffffff", zorder=5)

    line_y = y + h - hh - 0.017
    step = (h - hh - 0.014) / max(1, len(fields))
    for f in fields:
        is_key = ("PK" in f or "FK" in f)
        ax.text(x + 0.008, line_y, f, ha="left", va="center", fontsize=6.8,
                fontweight="bold" if is_key else "normal",
                color="#1d4ed8" if "PK" in f else ("#7c3aed" if "FK" in f else "#1e293b"),
                family="monospace", zorder=5)
        line_y -= step


def make_enterprise_erd():
    fig, ax = plt.subplots(figsize=(15.2, 10.4), dpi=300)
    ax.set_xlim(0, 1)
    ax.set_ylim(0, 1)
    ax.axis("off")
    fig.patch.set_facecolor("#ffffff")

    ax.text(0.5, 0.974, "Aligned Enterprise Entity Relationship Diagram (MySQL 8.0 InnoDB Schema)",
            ha="center", va="center", fontsize=14.5, fontweight="bold", color="#0f172a")
    ax.text(0.5, 0.948, "12 Normalized Tables — Aligned with Spring Data JPA Entities, RBAC Security, Multi-Warehouse Inventory, AI Forecasts & PO/GRN Lifecycle",
            ha="center", va="center", fontsize=8.9, color="#475569")

    # Row 1
    draw_entity(ax, 0.03, 0.72, 0.20, 0.19, "USERS", [
        "PK  user_id : BIGINT",
        "    full_name : VARCHAR",
        "UK  email : VARCHAR",
        "    password_hash : VARCHAR",
        "    role : ADMIN|MGR|STAFF",
        "    active : BOOLEAN"
    ], header_fc="#1e3a8a", ec="#1e40af")

    draw_entity(ax, 0.29, 0.695, 0.22, 0.225, "PRODUCTS", [
        "PK  product_id : BIGINT",
        "UK  sku : VARCHAR",
        "    name, category : VARCHAR",
        "    unit_cost, unit_price",
        "    reorder_level, safety_stock",
        "    abc_class, xyz_class",
        "FK  supplier_id -> SUPPLIERS",
        "FK  user_id -> USERS"
    ], header_fc="#0f766e", ec="#0d9488")

    draw_entity(ax, 0.57, 0.705, 0.20, 0.205, "SUPPLIERS", [
        "PK  supplier_id : BIGINT",
        "UK  supplier_code : VARCHAR",
        "    name, contact_person",
        "    contact_email, phone",
        "    lead_time_days : INT",
        "    avg_actual_lead_time",
        "    reliability_score : DOUBLE"
    ], header_fc="#1e3a8a", ec="#1e40af")

    draw_entity(ax, 0.81, 0.72, 0.17, 0.19, "WAREHOUSES", [
        "PK  warehouse_id : BIGINT",
        "UK  code : VARCHAR",
        "    name, location",
        "    capacity_units : INT",
        "    manager_name",
        "    active : BOOLEAN"
    ], header_fc="#1e3a8a", ec="#1e40af")

    # Row 2
    draw_entity(ax, 0.03, 0.395, 0.20, 0.20, "INVENTORY", [
        "PK  inventory_id : BIGINT",
        "FK  product_id -> PRODUCTS",
        "FK  warehouse_id -> WAREHOUSES",
        "    available_qty : INT",
        "    reserved_qty : INT",
        "    version : BIGINT (Lock)",
        "    last_updated : TIMESTAMP"
    ], header_fc="#0369a1", ec="#0284c7")

    draw_entity(ax, 0.27, 0.395, 0.20, 0.20, "SALES", [
        "PK  sale_id : BIGINT",
        "UK  sale_code : VARCHAR",
        "FK  product_id -> PRODUCTS",
        "FK  warehouse_id -> WAREHOUSES",
        "    quantity_sold : INT",
        "    total_amount : DECIMAL",
        "    sale_date, channel"
    ], header_fc="#0369a1", ec="#0284c7")

    draw_entity(ax, 0.525, 0.39, 0.215, 0.21, "DEMAND_FORECASTS", [
        "PK  forecast_id : BIGINT",
        "FK  product_id -> PRODUCTS",
        "    horizon_days : INT",
        "    predicted_daily_demand",
        "    dynamic_rop, rec_qty",
        "    model_used : VARCHAR",
        "    mae, rmse, mape, r2",
        "    cold_start_fallback"
    ], header_fc="#6d28d9", ec="#7c3aed")

    draw_entity(ax, 0.78, 0.395, 0.20, 0.205, "REORDER_ALERTS", [
        "PK  alert_id : BIGINT",
        "FK  product_id -> PRODUCTS",
        "FK  warehouse_id -> WAREHOUSES",
        "    current_qty, dynamic_rop",
        "    recommended_qty : INT",
        "    priority : CRIT|HIGH|MED",
        "    status : PEND|ORD|RES"
    ], header_fc="#b91c1c", ec="#dc2626")

    # Row 3
    draw_entity(ax, 0.03, 0.085, 0.205, 0.20, "STOCK_MOVEMENTS", [
        "PK  movement_id : BIGINT",
        "FK  product_id -> PRODUCTS",
        "FK  warehouse_id -> WAREHOUSES",
        "    movement_type : VARCHAR",
        "    quantity_delta : INT",
        "    balance_after : INT",
        "    reference_code, actor"
    ], header_fc="#334155", ec="#475569")

    draw_entity(ax, 0.275, 0.085, 0.22, 0.20, "PURCHASE_ORDERS", [
        "PK  po_id : BIGINT",
        "UK  po_number : VARCHAR",
        "FK  supplier_id -> SUPPLIERS",
        "FK  warehouse_id -> WAREHOUSES",
        "FK  alert_id -> REORDER_ALERTS",
        "    status, total_amount",
        "    expected/actual_delivery"
    ], header_fc="#c2410c", ec="#ea580c")

    draw_entity(ax, 0.54, 0.095, 0.20, 0.18, "PURCHASE_ORDER_ITEMS", [
        "PK  po_item_id : BIGINT",
        "FK  po_id -> PURCHASE_ORDERS",
        "FK  product_id -> PRODUCTS",
        "    ordered_qty : INT",
        "    received_qty : INT",
        "    unit_cost, line_total"
    ], header_fc="#c2410c", ec="#ea580c")

    draw_entity(ax, 0.78, 0.095, 0.20, 0.18, "AUDIT_LOGS", [
        "PK  audit_id : BIGINT",
        "    actor_email : VARCHAR",
        "    actor_role : VARCHAR",
        "    action : VARCHAR",
        "    entity_type, entity_id",
        "    details, created_at"
    ], header_fc="#334155", ec="#475569")

    # Clean non-overlapping connectors
    arrow(ax, 0.23, 0.815, 0.29, 0.815, label="1:N", lx=0.26, ly=0.838)
    arrow(ax, 0.57, 0.815, 0.51, 0.815, label="1:N", lx=0.54, ly=0.838)
    arrow(ax, 0.33, 0.695, 0.14, 0.595, label="1:N", lx=0.23, ly=0.655)
    arrow(ax, 0.37, 0.695, 0.37, 0.595, label="1:N", lx=0.395, ly=0.645)
    arrow(ax, 0.45, 0.695, 0.61, 0.60, label="1:N", lx=0.54, ly=0.655)
    poly_arrow(ax, [(0.51, 0.71), (0.555, 0.665), (0.835, 0.665), (0.835, 0.60)], color="#334155", lw=1.4)
    ax.text(0.69, 0.678, "1:N (triggers alerts)", ha="center", va="center", fontsize=7.2, fontweight="bold",
            color="#334155", bbox=dict(boxstyle="round,pad=0.14", fc="#ffffff", ec="none"), zorder=7)

    # Warehouse -> Alerts
    arrow(ax, 0.905, 0.72, 0.905, 0.60, label="1:N", lx=0.928, ly=0.66, color="#0284c7")

    # Inventory -> Stock Movements Ledger
    arrow(ax, 0.13, 0.395, 0.13, 0.285, label="Ledger", lx=0.17, ly=0.34, color="#475569")

    # Suppliers -> Purchase Orders routed cleanly through the vertical corridor between SALES & DEMAND_FORECASTS
    poly_arrow(ax, [(0.60, 0.705), (0.60, 0.632), (0.497, 0.632), (0.497, 0.338), (0.37, 0.338), (0.37, 0.285)],
               color="#ea580c", lw=1.4)
    ax.text(0.435, 0.352, "1:N (Supplier POs)", ha="center", va="center", fontsize=7.1, fontweight="bold",
            color="#c2410c", bbox=dict(boxstyle="round,pad=0.14", fc="#ffffff", ec="none"), zorder=7)

    # Reorder Alerts -> Purchase Orders routed cleanly in the horizontal corridor below Row 2
    poly_arrow(ax, [(0.88, 0.395), (0.88, 0.34), (0.445, 0.34), (0.445, 0.285)], color="#dc2626", lw=1.4, ls="--")
    ax.text(0.665, 0.354, "1-Click Alert -> PO", ha="center", va="center", fontsize=7.2, fontweight="bold",
            color="#b91c1c", bbox=dict(boxstyle="round,pad=0.14", fc="#ffffff", ec="none"), zorder=7)

    # PO -> PO Items
    arrow(ax, 0.495, 0.185, 0.54, 0.185, label="1:N", lx=0.517, ly=0.208, color="#ea580c")

    ax.text(0.03, 0.04, "Color Legend:   [Navy] Master Data   [Teal] Central SKU Hub   [Blue] Transactions   [Purple] AI/ML Forecasts   [Red] Reorder Alerts   [Orange] Procurement (PO/GRN)   [Slate] Ledger & Audit",
            ha="left", va="center", fontsize=7.9, color="#334155")
    ax.text(0.5, 0.015, "Fig 3. Aligned Enterprise Entity Relationship Diagram (12 Normalized MySQL 8.0 Tables)",
            ha="center", va="center", fontsize=9.2, style="italic", color="#334155")

    out_path = OUT_DIR / "fig_3_aligned_enterprise_erd.png"
    fig.savefig(out_path, dpi=300, bbox_inches="tight", pad_inches=0.16)
    plt.close(fig)
    shutil.copy2(out_path, ART_DIR / out_path.name)
    return out_path


if __name__ == "__main__":
    p1 = make_system_workflow()
    p2 = make_ml_pipeline()
    p3 = make_enterprise_erd()
    print("Generated:", p1, p2, p3, sep="\n  ")
