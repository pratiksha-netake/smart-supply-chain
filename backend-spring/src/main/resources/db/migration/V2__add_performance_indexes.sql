-- V2: Composite indexes targeting high-frequency supply chain queries

CREATE INDEX idx_perf_alerts_product_status_created
    ON reorder_alerts (product_id, status, created_at);

CREATE INDEX idx_perf_sales_warehouse_date
    ON sales (warehouse_id, sale_date);

CREATE INDEX idx_perf_movements_created
    ON stock_movements (created_at);

CREATE INDEX idx_perf_po_status_created
    ON purchase_orders (status, created_at);

CREATE INDEX idx_perf_products_active_name
    ON products (active, name);

CREATE INDEX idx_perf_forecasts_product_gen
    ON demand_forecasts (product_id, generated_at);