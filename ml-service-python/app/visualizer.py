"""
Matplotlib Analytical Chart Generator (SRS Section 3.1.1 & 3.2.6).
Generates high-DPI PNG forecast plots encoded in Base64 for dashboard rendering & export.
"""

from __future__ import annotations

import base64
import io
from typing import List

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.dates as mdates
import pandas as pd

from .schemas import ForecastPoint, HistoricalPoint


def render_forecast_chart_base64(
    product_name: str,
    model_name: str,
    historical: List[HistoricalPoint],
    forecast: List[ForecastPoint],
    rop_daily: float,
) -> str:
    fig, ax = plt.subplots(figsize=(9.5, 4.0), dpi=120)
    fig.patch.set_facecolor("#ffffff")
    ax.set_facecolor("#f8fafc")

    if historical:
        h_dates = pd.to_datetime([h.date for h in historical])
        h_vals = [h.actual_qty for h in historical]
        h_roll = [h.rolling_7d for h in historical]
        ax.plot(h_dates, h_vals, color="#94a3b8", linewidth=1.2, alpha=0.75, label="Actual Daily Sales")
        ax.plot(h_dates, h_roll, color="#2563eb", linewidth=2.0, label="7-Day Rolling Mean")

    if forecast:
        f_dates = pd.to_datetime([f.date for f in forecast])
        f_vals = [f.predicted_qty for f in forecast]
        f_low = [f.lower_bound for f in forecast]
        f_high = [f.upper_bound for f in forecast]
        ax.plot(f_dates, f_vals, color="#059669", linewidth=2.4, linestyle="--", label=f"AI Forecast ({model_name})")
        ax.fill_between(f_dates, f_low, f_high, color="#10b981", alpha=0.16, label="95% Confidence Band")

    ax.axhline(y=rop_daily, color="#dc2626", linestyle=":", linewidth=1.5, label="Daily ROP Rate")
    ax.set_title(f"Demand Forecast — {product_name}", fontsize=11.5, fontweight="bold", color="#0f172a", pad=10)
    ax.set_ylabel("Units / Day", fontsize=9.5, color="#334155")
    ax.grid(True, linestyle="--", alpha=0.35, color="#cbd5e1")
    ax.xaxis.set_major_formatter(mdates.DateFormatter("%b %d"))
    fig.autofmt_xdate(rotation=25)
    ax.legend(loc="upper left", fontsize=8.2, frameon=True, facecolor="#ffffff", edgecolor="#e2e8f0")

    plt.tight_layout()
    buf = io.BytesIO()
    fig.savefig(buf, format="png", dpi=120)
    plt.close(fig)
    buf.seek(0)
    return base64.b64encode(buf.read()).decode("ascii")
