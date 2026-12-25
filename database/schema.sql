-- =============================================================================
-- AI-Powered Smart Supply Chain & Inventory Management System
-- Production MySQL 8.0+ Relational Database Schema (InnoDB, ACID-Compliant)
-- Extends Stage 1 ERD with Multi-Warehouse, Stock Ledger, Purchase Orders & Audit
-- =============================================================================

CREATE DATABASE IF NOT EXISTS smart_supply_chain
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smart_supply_chain;

-- 1. USERS (Module 1: Authentication & RBAC)
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'ADMIN, MANAGER, STAFF',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    email_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    auto_reorder_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. WAREHOUSES (Large-Scale Multi-Warehouse Support)
CREATE TABLE IF NOT EXISTS warehouses (
    warehouse_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    location VARCHAR(200) NOT NULL,
    capacity_units INT NOT NULL DEFAULT 10000,
    manager_name VARCHAR(120),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. SUPPLIERS (Module 2: Vendor Profiles & Lead Time Performance)
CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    contact_person VARCHAR(120),
    contact_email VARCHAR(160) NOT NULL,
    phone VARCHAR(30),
    address VARCHAR(255),
    lead_time_days INT NOT NULL DEFAULT 7,
    avg_actual_lead_time_days DOUBLE DEFAULT 7.0,
    reliability_score DOUBLE DEFAULT 95.0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_suppliers_name (name)
) ENGINE=InnoDB;

-- 4. PRODUCTS (Module 2: Central SKU Catalog + ABC-XYZ Classification)
CREATE TABLE IF NOT EXISTS products (
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(180) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT,
    unit_cost DECIMAL(12, 2) NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    reorder_level INT NOT NULL DEFAULT 25,
    safety_stock INT NOT NULL DEFAULT 15,
    review_period_days INT NOT NULL DEFAULT 7,
    abc_class VARCHAR(4) DEFAULT 'B',
    xyz_class VARCHAR(4) DEFAULT 'Y',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    supplier_id BIGINT NOT NULL,
    user_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
    CONSTRAINT fk_products_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_products_category (category),
    INDEX idx_products_supplier (supplier_id)
) ENGINE=InnoDB;

-- 5. INVENTORY (Module 3: Multi-Warehouse Real-Time Balances with Optimistic Locking)
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    available_qty INT NOT NULL DEFAULT 0,
    reserved_qty INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_inventory_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    UNIQUE KEY uk_inventory_product_warehouse (product_id, warehouse_id),
    INDEX idx_inventory_product (product_id),
    INDEX idx_inventory_warehouse (warehouse_id)
) ENGINE=InnoDB;

-- 6. STOCK_MOVEMENTS (Immutable Ledger for Full Traceability)
CREATE TABLE IF NOT EXISTS stock_movements (
    movement_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    movement_type VARCHAR(30) NOT NULL COMMENT 'SALE, RESTOCK, TRANSFER_IN, TRANSFER_OUT, ADJUSTMENT, PO_RECEIPT',
    quantity_delta INT NOT NULL,
    balance_after INT NOT NULL,
    reference_code VARCHAR(64),
    notes VARCHAR(255),
    performed_by VARCHAR(160),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movements_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_movements_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    INDEX idx_movements_product_date (product_id, created_at)
) ENGINE=InnoDB;

-- 7. SALES (Module 3: Historical Time-Series Transactions for ML Training)
CREATE TABLE IF NOT EXISTS sales (
    sale_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_code VARCHAR(48) NOT NULL UNIQUE,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity_sold INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    total_amount DECIMAL(14, 2) NOT NULL,
    sale_date DATE NOT NULL,
    channel VARCHAR(30) NOT NULL DEFAULT 'STORE',
    recorded_by VARCHAR(160),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_sales_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    INDEX idx_sales_product_date (product_id, sale_date),
    INDEX idx_sales_date (sale_date)
) ENGINE=InnoDB;

-- 8. DEMAND_FORECASTS (Module 4: AI/ML Forecasts, Metrics & Explainability)
CREATE TABLE IF NOT EXISTS demand_forecasts (
    forecast_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    horizon_days INT NOT NULL DEFAULT 30,
    predicted_daily_demand DOUBLE NOT NULL,
    predicted_total_demand DOUBLE NOT NULL,
    confidence_lower DOUBLE,
    confidence_upper DOUBLE,
    dynamic_rop INT,
    computed_safety_stock INT,
    recommended_reorder_qty INT,
    model_used VARCHAR(64) NOT NULL,
    mae DOUBLE,
    rmse DOUBLE,
    mape DOUBLE,
    r2_score DOUBLE,
    cold_start_fallback BOOLEAN NOT NULL DEFAULT FALSE,
    model_comparison_json LONGTEXT,
    feature_importance_json LONGTEXT,
    forecast_series_json LONGTEXT,
    chart_base64 LONGTEXT,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_forecasts_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    INDEX idx_forecasts_product_gen (product_id, generated_at)
) ENGINE=InnoDB;

-- 9. REORDER_ALERTS (Module 5: Automated Low-Stock & Smart Replenishment Alerts)
CREATE TABLE IF NOT EXISTS reorder_alerts (
    alert_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT,
    current_qty INT NOT NULL,
    reorder_level INT NOT NULL,
    dynamic_rop INT,
    predicted_demand DOUBLE,
    recommended_qty INT NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, APPROVED, ORDERED, RESOLVED, DISMISSED',
    reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    CONSTRAINT fk_alerts_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_alerts_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    INDEX idx_alerts_status (status),
    INDEX idx_alerts_product (product_id)
) ENGINE=InnoDB;

-- 10. PURCHASE_ORDERS (Large-Scale Procurement & GRN Workflow)
CREATE TABLE IF NOT EXISTS purchase_orders (
    po_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_number VARCHAR(48) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT, APPROVED, ORDERED, RECEIVED, CANCELLED',
    total_amount DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    expected_delivery_date DATE,
    actual_delivery_date DATE,
    alert_id BIGINT,
    created_by VARCHAR(160),
    approved_by VARCHAR(160),
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
    CONSTRAINT fk_po_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    CONSTRAINT fk_po_alert FOREIGN KEY (alert_id) REFERENCES reorder_alerts(alert_id),
    INDEX idx_po_status (status),
    INDEX idx_po_supplier (supplier_id)
) ENGINE=InnoDB;

-- 11. PURCHASE_ORDER_ITEMS
CREATE TABLE IF NOT EXISTS purchase_order_items (
    po_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    ordered_qty INT NOT NULL,
    received_qty INT NOT NULL DEFAULT 0,
    unit_cost DECIMAL(12, 2) NOT NULL,
    line_total DECIMAL(14, 2) NOT NULL,
    CONSTRAINT fk_po_items_po FOREIGN KEY (po_id) REFERENCES purchase_orders(po_id) ON DELETE CASCADE,
    CONSTRAINT fk_po_items_product FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- 12. AUDIT_LOGS (Enterprise Compliance & Governance Trail)
CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_email VARCHAR(160) NOT NULL,
    actor_role VARCHAR(30) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(64),
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_entity (entity_type, created_at),
    INDEX idx_audit_actor (actor_email)
) ENGINE=InnoDB;
