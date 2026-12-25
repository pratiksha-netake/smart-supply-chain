"""
SmartSupply AI — FastAPI AI/ML Microservice Entrypoint.
Exposes RESTful endpoints consumed by the Java Spring Boot backend:
  - GET  /health
  - POST /api/ml/forecast
  - POST /api/ml/forecast/batch
  - POST /api/ml/analytics/abc-xyz
  - POST /api/ml/analytics/anomalies
"""

from __future__ import annotations

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from .analytics_engine import compute_abc_xyz, detect_sales_anomalies
from .forecaster import HAS_XGBOOST, run_demand_forecast
from .schemas import (
    AbcXyzRequest,
    AbcXyzResponse,
    AnomalyRequest,
    AnomalyResponse,
    BatchForecastRequest,
    BatchForecastResponse,
    ForecastRequest,
    ForecastResponse,
)

app = FastAPI(
    title="SmartSupply AI — ML Forecasting & Analytics Engine",
    version="2.0.0",
    description=(
        "Dedicated Python AI/ML microservice for multi-model demand forecasting "
        "(Linear Regression, Random Forest, Gradient Boosting, XGBoost), "
        "Dynamic ROP & Reorder optimization, ABC-XYZ segmentation, and Anomaly Detection."
    ),
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
def health() -> dict:
    models = ["Linear Regression (Ridge)", "Random Forest Regressor", "Gradient Boosting Regressor"]
    if HAS_XGBOOST:
        models.append("XGBoost Regressor")
    return {
        "status": "UP",
        "service": "smart-supply-ml-engine",
        "version": "2.0.0",
        "xgboost_enabled": HAS_XGBOOST,
        "available_models": models,
    }


@app.post("/api/ml/forecast", response_model=ForecastResponse)
def forecast_product(request: ForecastRequest) -> ForecastResponse:
    return run_demand_forecast(request)


@app.post("/api/ml/forecast/batch", response_model=BatchForecastResponse)
def forecast_batch(request: BatchForecastRequest) -> BatchForecastResponse:
    results = [run_demand_forecast(item) for item in request.items]
    alerts = sum(1 for r in results if r.reorder_decision.low_stock_alert)
    return BatchForecastResponse(
        results=results,
        total_processed=len(results),
        alerts_triggered=alerts,
    )


@app.post("/api/ml/analytics/abc-xyz", response_model=AbcXyzResponse)
def abc_xyz_analysis(request: AbcXyzRequest) -> AbcXyzResponse:
    return compute_abc_xyz(request)


@app.post("/api/ml/analytics/anomalies", response_model=AnomalyResponse)
def anomaly_detection(request: AnomalyRequest) -> AnomalyResponse:
    return detect_sales_anomalies(request)
