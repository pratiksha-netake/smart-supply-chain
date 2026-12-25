from __future__ import annotations

from typing import Dict, List, Optional
from pydantic import BaseModel, Field


class DailySalePoint(BaseModel):
    sale_date: str = Field(..., description="ISO date YYYY-MM-DD")
    quantity: float = Field(..., ge=0)


class ForecastRequest(BaseModel):
    product_id: int
    sku: str
    product_name: str
    category: str = "General"
    current_stock: int = Field(..., ge=0)
    lead_time_days: int = Field(7, ge=1)
    review_period_days: int = Field(7, ge=1)
    base_safety_stock: int = Field(10, ge=0)
    static_reorder_level: int = Field(20, ge=0)
    horizon_days: int = Field(30, ge=7, le=180)
    service_level_z: float = Field(1.645, ge=1.0, le=3.0)
    historical_sales: List[DailySalePoint] = Field(default_factory=list)
    category_avg_daily_demand: Optional[float] = None
    include_matplotlib_chart: bool = True


class ModelMetric(BaseModel):
    model_name: str
    mae: float
    rmse: float
    mape: float
    r2: float
    selected: bool = False


class ForecastPoint(BaseModel):
    date: str
    predicted_qty: float
    lower_bound: float
    upper_bound: float


class HistoricalPoint(BaseModel):
    date: str
    actual_qty: float
    rolling_7d: float


class ReorderDecision(BaseModel):
    dynamic_rop: int
    computed_safety_stock: int
    recommended_reorder_qty: int
    low_stock_alert: bool
    priority: str
    days_of_stock_cover: float
    reason: str


class ForecastResponse(BaseModel):
    product_id: int
    sku: str
    product_name: str
    horizon_days: int
    predicted_daily_demand: float
    predicted_total_demand: float
    confidence_lower: float
    confidence_upper: float
    model_used: str
    cold_start_fallback: bool
    mae: float
    rmse: float
    mape: float
    r2_score: float
    model_comparison: List[ModelMetric]
    feature_importance: Dict[str, float]
    historical_series: List[HistoricalPoint]
    forecast_series: List[ForecastPoint]
    reorder_decision: ReorderDecision
    chart_base64: Optional[str] = None


class BatchForecastRequest(BaseModel):
    items: List[ForecastRequest]


class BatchForecastResponse(BaseModel):
    results: List[ForecastResponse]
    total_processed: int
    alerts_triggered: int


class AbcXyzProductInput(BaseModel):
    product_id: int
    sku: str
    product_name: str
    category: str
    unit_price: float
    daily_quantities: List[float]


class AbcXyzItemResult(BaseModel):
    product_id: int
    sku: str
    product_name: str
    category: str
    total_revenue: float
    revenue_share_pct: float
    cumulative_revenue_pct: float
    demand_cv: float
    abc_class: str
    xyz_class: str
    matrix_segment: str
    recommended_policy: str


class AbcXyzRequest(BaseModel):
    products: List[AbcXyzProductInput]


class AbcXyzResponse(BaseModel):
    items: List[AbcXyzItemResult]
    matrix_counts: Dict[str, int]


class AnomalyProductInput(BaseModel):
    product_id: int
    sku: str
    product_name: str
    sales: List[DailySalePoint]


class AnomalyRecord(BaseModel):
    product_id: int
    sku: str
    product_name: str
    sale_date: str
    actual_qty: float
    expected_qty: float
    z_score: float
    anomaly_type: str
    severity: str


class AnomalyRequest(BaseModel):
    products: List[AnomalyProductInput]


class AnomalyResponse(BaseModel):
    anomalies: List[AnomalyRecord]
    total_scanned_points: int
