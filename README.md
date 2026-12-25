# AI-Powered Smart Supply Chain & Inventory Management System (Enterprise v2.0)

> **Final Year Computer Engineering Project (ZCOER, Pune)**  
> A production-grade, decoupled multi-tier enterprise supply-chain platform combining **Java Spring Boot 3**, **MySQL 8.0**, a dedicated **Python FastAPI AI/ML Microservice** (Scikit-learn, XGBoost, Matplotlib), and a **Role-Based HTML5 / Bootstrap 5 / ES6 JS / Chart.js Web Dashboard**.

---

## System Architecture

```text
+-----------------------------------+       JWT + REST       +----------------------------------------+
|  Web Frontend (Port 8080 / 3000)  | <--------------------> |  Java Spring Boot 3 Core API (:8080)   |
|  HTML5, CSS3, Bootstrap 5,        |                        |  - Spring Security + JWT + BCrypt RBAC |
|  Modular ES6 JS, Chart.js         |                        |  - Multi-Warehouse & Stock Ledger      |
+-----------------------------------+                        |  - Sales & Bulk CSV ETL Ingestion      |
                                                             |  - Reorder Alerts & Purchase Orders    |
                                                             |  - OpenAPI / Swagger + Audit Trail     |
                                                             +-------------------+--------------------+
                                                                                 |
                                                     +---------------------------+---------------------------+
                                                     |                                                       |
                                                     v                                                       v
                                    +----------------------------------+                   +-----------------------------------+
                                    |  MySQL 8.0 (InnoDB ACID DB)      |                   |  Python FastAPI ML Engine (:8001) |
                                    |  - 12 Normalized Tables          |                   |  - Multi-Model Tournament:        |
                                    |  - Optimistic Locking (@Version) |                   |    Ridge, RF, GBR, XGBoost        |
                                    |  - Dev H2 Profile Supported      |                   |  - Dynamic Safety Stock & ROP     |
                                    +----------------------------------+                   |  - Cold-Start Category Fallback   |
                                                                                           |  - ABC-XYZ & Isolation Forest     |
                                                                                           |  - High-DPI Matplotlib Plots      |
                                                                                           +-----------------------------------+
```

---

## Implemented Modules (All 6 SRS Modules + Large-Scale Enterprise Extensions)

1. **Module 1 — User Authentication & Role-Based Access Control (RBAC)**
   - Stateless JWT authentication + BCrypt password hashing.
   - Three roles enforced on both backend (`@PreAuthorize`) and UI:
     - **Admin** (`admin@smartsupply.ai` / `admin123`): Full control, user provisioning, role/status management, audit trail.
     - **Manager** (`manager@smartsupply.ai` / `manager123`): AI forecasting, batch runs, ABC-XYZ analytics, PO issuance, catalog management.
     - **Staff** (`staff@smartsupply.ai` / `staff123`): Daily sales logging, stock adjustments, inter-warehouse transfers, GRN receiving.
2. **Module 2 — Product & Supplier Master Management**
   - Full CRUD + search/category filtering for SKUs (unit cost, selling price, gross margin, reorder level, safety stock, review period, ABC-XYZ tier) and Suppliers (SLA lead time, tracked actual lead time, dynamic reliability score).
3. **Module 3 — Multi-Warehouse Inventory, Sales & Bulk CSV ETL**
   - Multi-warehouse stock positions (`WH-PUN-01`, `WH-MUM-02`, `WH-BLR-03`) with `@Version` optimistic locking.
   - Atomic inter-warehouse stock transfers (`TRANSFER_OUT` + `TRANSFER_IN`).
   - Immutable `stock_movements` ledger for every sale, restock, adjustment, transfer, and GRN receipt.
   - Bulk CSV historical sales importer (`/api/v1/sales/import-csv`) + synthetic 365-day dataset generator (`database/seed_generator.py`).
4. **Module 4 — Python AI/ML Demand Forecasting & Advanced Analytics**
   - Automated cleaning (continuous daily reindexing, missing-date handling, IQR winsorization) & lag/rolling/cyclical calendar feature engineering (`D_{t-1}`, `D_{t-7}`, `D_{t-14}`, 7d/14d rolling stats, sine/cosine day-of-year).
   - **Multi-Model Tournament** benchmarking Linear Regression (Ridge), Random Forest, Gradient Boosting, and XGBoost on a strict chronological 80/20 split (no leakage), selecting the lowest-RMSE champion model.
   - **Cold-Start Fallback**: SKUs with `< 28` days of history automatically blend sparse observations with category velocity priors (explicitly addressing Report Section 5.3).
   - **Explainable AI** feature importances + **Matplotlib** high-DPI downloadable PNG plots.
   - **ABC-XYZ Segmentation** & **Isolation Forest Anomaly Detection** (addressing Report Section 7.2 Future Work).
5. **Module 5 — Automated Low-Stock Detection, Reorder Alerts & Purchase Order (PO / GRN) Lifecycle**
   - Computes statistical safety stock ($S_{\text{safety}} = \max(\text{base}, \lceil z \cdot \sigma_D \cdot \sqrt{L} \rceil)$), Dynamic Reorder Point ($\text{ROP} = \lceil \hat{D}_{\text{avg}} \cdot L + S_{\text{safety}} \rceil$), and Recommended Reorder Quantity ($Q_{\text{reorder}} = \max(0, \lceil \hat{D}_{\text{avg}} \cdot (L + R) + S_{\text{safety}} - S_{\text{current}} \rceil)$).
   - 1-click convert any Reorder Alert into a formal **Purchase Order**, and 1-click **Receive GRN** to replenish warehouse stock, resolve the alert, and update supplier delivery reliability.
6. **Module 6 — Executive Analytics Dashboard, Reports & Audit Governance**
   - Live KPIs, Chart.js visualizations, downloadable CSV exports (Inventory, Sales, AI Forecasts), printable executive PDF view, and immutable Audit Logs.

---

## Quick Start (Windows Local Run)

### Option A: One-Command Local Launcher (Recommended for Development & Demo)
```powershell
.\start-local.ps1
```
- Uses zero-config H2 (MySQL compatibility mode) seeded automatically with 3 Warehouses, 6 Suppliers, 14 SKUs (including 2 Cold-Start SKUs), and 2,171 realistic seasonal daily sales rows!
- Pass `-UseMySQL` (`.\start-local.ps1 -UseMySQL`) to connect directly to your local MySQL 8.0 Server (`smart_supply_chain` database).

### Option B: Full Docker Compose Stack (MySQL 8.0 + Spring Boot + Python ML + Nginx)
```powershell
docker compose up --build
```
- Frontend Portal: `http://localhost:3000`
- Spring Boot API & Swagger UI: `http://localhost:8080/swagger-ui.html`
- Python FastAPI ML Swagger Docs: `http://localhost:8001/docs`

---

## Running Automated Tests

### Python AI/ML Tests (Pytest)
```powershell
cd ml-service-python
.\.venv\Scripts\pytest.exe -v
```

### Java Spring Boot Integration Tests (JUnit 5 + MockMvc)
```powershell
cd backend-spring
.\mvnw.cmd test
```

### Generating Large-Scale Historical CSV for Bulk Upload Demo
```powershell
python database/seed_generator.py --days 365 --out database/sample_bulk_sales.csv
```
Upload `database/sample_bulk_sales.csv` from **Sales & CSV Import → Bulk Historical Sales CSV Importer**.
