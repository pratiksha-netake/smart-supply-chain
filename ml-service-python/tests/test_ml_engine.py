from datetime import date, timedelta
import math
import random

from fastapi.testclient import TestClient

from app.main import app
from app.reorder_engine import compute_reorder_decision

client = TestClient(app)


def _generate_sales(days: int, base: float = 12.0, anomaly_day: int | None = None):
    rng = random.Random(101)
    start = date.today() - timedelta(days=days)
    pts = []
    for i in range(days):
        d = start + timedelta(days=i)
        q = base + 2.5 * math.sin(2 * math.pi * i / 7.0) + rng.gauss(0, 0.8)
        if anomaly_day is not None and i == anomaly_day:
            q = base * 4.0
        pts.append({"sale_date": d.isoformat(), "quantity": max(1, round(q))})
    return pts


def test_health_endpoint():
    res = client.get("/health")
    assert res.status_code == 200
    body = res.json()
    assert body["status"] == "UP"
    assert len(body["available_models"]) >= 3


def test_reorder_formulas_match_srs():
    # D_avg=10, L=5, R=7, base_safety=15, current=40 -> ROP = ceil(10*5 + max(15, ...))
    decision = compute_reorder_decision(
        predicted_daily_demand=10.0,
        demand_std_daily=1.0,
        current_stock=40,
        lead_time_days=5,
        review_period_days=7,
        base_safety_stock=15,
        static_reorder_level=20,
    )
    assert decision.dynamic_rop == 65
    assert decision.low_stock_alert is True
    # Q_reorder = ceil(10*(5+7) + 15 - 40) = 95
    assert decision.recommended_reorder_qty == 95


def test_ml_forecast_full_history():
    payload = {
        "product_id": 1,
        "sku": "SKU-1001",
        "product_name": "Wireless Optical Mouse",
        "category": "Electronics",
        "current_stock": 35,
        "lead_time_days": 5,
        "review_period_days": 7,
        "base_safety_stock": 15,
        "static_reorder_level": 25,
        "horizon_days": 30,
        "historical_sales": _generate_sales(90, base=14.0),
        "include_matplotlib_chart": True,
    }
    res = client.post("/api/ml/forecast", json=payload)
    assert res.status_code == 200
    data = res.json()
    assert data["cold_start_fallback"] is False
    assert len(data["forecast_series"]) == 30
    assert len(data["model_comparison"]) >= 3
    assert data["predicted_daily_demand"] > 8.0
    assert data["chart_base64"] is not None and len(data["chart_base64"]) > 100
    assert data["reorder_decision"]["low_stock_alert"] is True


def test_cold_start_fallback():
    payload = {
        "product_id": 99,
        "sku": "SKU-NEW-01",
        "product_name": "New Smart Dock",
        "category": "Electronics",
        "current_stock": 10,
        "lead_time_days": 7,
        "review_period_days": 7,
        "base_safety_stock": 10,
        "static_reorder_level": 15,
        "horizon_days": 14,
        "historical_sales": _generate_sales(5, base=8.0),
        "category_avg_daily_demand": 9.5,
        "include_matplotlib_chart": False,
    }
    res = client.post("/api/ml/forecast", json=payload)
    assert res.status_code == 200
    data = res.json()
    assert data["cold_start_fallback"] is True
    assert "Cold-Start" in data["model_used"]
    assert len(data["forecast_series"]) == 14


def test_abc_xyz_and_anomaly_detection():
    abc_res = client.post(
        "/api/ml/analytics/abc-xyz",
        json={
            "products": [
                {"product_id": 1, "sku": "SKU-1", "product_name": "Monitor", "category": "Tech", "unit_price": 15000, "daily_quantities": [5, 5, 6, 5, 5, 6]},
                {"product_id": 2, "sku": "SKU-2", "product_name": "Cable", "category": "Acc", "unit_price": 300, "daily_quantities": [1, 12, 0, 15, 2, 18]},
            ]
        },
    )
    assert abc_res.status_code == 200
    items = abc_res.json()["items"]
    assert items[0]["abc_class"] == "A"
    assert items[0]["xyz_class"] == "X"

    anom_res = client.post(
        "/api/ml/analytics/anomalies",
        json={
            "products": [
                {"product_id": 1, "sku": "SKU-1", "product_name": "Mouse", "sales": _generate_sales(60, base=10.0, anomaly_day=45)}
            ]
        },
    )
    assert anom_res.status_code == 200
    assert len(anom_res.json()["anomalies"]) >= 1
