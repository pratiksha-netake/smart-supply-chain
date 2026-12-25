"""
Data Cleaning & Temporal Feature Engineering Pipeline (Pandas + NumPy).
Implements SRS Module 4 preprocessing:
  - Date parsing, daily aggregation, and continuous date-index reindexing
  - Handling missing dates & zero-sale days
  - IQR-based outlier capping for robust model training
  - Temporal, lag (D_{t-1}, D_{t-7}, D_{t-14}), rolling mean/std, and cyclical calendar features
"""

from __future__ import annotations

import math
from typing import List, Tuple

import numpy as np
import pandas as pd

from .schemas import DailySalePoint

FEATURE_COLUMNS = [
    "lag_1",
    "lag_7",
    "lag_14",
    "rolling_mean_7",
    "rolling_mean_14",
    "rolling_std_7",
    "day_of_week",
    "is_weekend",
    "day_of_month",
    "month",
    "sin_doy",
    "cos_doy",
    "trend_idx",
]


def build_clean_daily_series(sales: List[DailySalePoint]) -> pd.DataFrame:
    """Aggregate raw sales points into a continuous, cleaned daily DataFrame."""
    if not sales:
        return pd.DataFrame(columns=["date", "raw_qty", "clean_qty", "rolling_7d"])

    df = pd.DataFrame(
        [{"date": pd.to_datetime(p.sale_date), "qty": float(p.quantity)} for p in sales]
    )
    daily = df.groupby("date", as_index=False)["qty"].sum().sort_values("date")

    full_idx = pd.date_range(start=daily["date"].min(), end=daily["date"].max(), freq="D")
    daily = daily.set_index("date").reindex(full_idx, fill_value=0.0).rename_axis("date").reset_index()
    daily = daily.rename(columns={"qty": "raw_qty"})

    # Mild IQR winsorization on positive values so isolated promo spikes don't distort baseline forecasts
    non_zero = daily.loc[daily["raw_qty"] > 0, "raw_qty"]
    if len(non_zero) >= 10:
        q1 = float(non_zero.quantile(0.25))
        q3 = float(non_zero.quantile(0.75))
        iqr = max(q3 - q1, 1.0)
        upper_cap = q3 + 2.2 * iqr
        daily["clean_qty"] = np.clip(daily["raw_qty"], 0.0, upper_cap)
    else:
        daily["clean_qty"] = daily["raw_qty"].astype(float)

    daily["rolling_7d"] = daily["raw_qty"].rolling(window=7, min_periods=1).mean()
    return daily


def engineer_features(daily_df: pd.DataFrame) -> Tuple[pd.DataFrame, pd.Series]:
    """Create supervised learning feature matrix X and target vector y."""
    df = daily_df.copy()
    series = df["clean_qty"]

    df["lag_1"] = series.shift(1)
    df["lag_7"] = series.shift(7)
    df["lag_14"] = series.shift(14)
    df["rolling_mean_7"] = series.shift(1).rolling(window=7, min_periods=1).mean()
    df["rolling_mean_14"] = series.shift(1).rolling(window=14, min_periods=1).mean()
    df["rolling_std_7"] = series.shift(1).rolling(window=7, min_periods=1).std().fillna(0.0)

    df["day_of_week"] = df["date"].dt.day_of_week
    df["is_weekend"] = (df["day_of_week"] >= 5).astype(int)
    df["day_of_month"] = df["date"].dt.day
    df["month"] = df["date"].dt.month
    doy = df["date"].dt.day_of_year
    df["sin_doy"] = np.sin(2.0 * math.pi * doy / 365.25)
    df["cos_doy"] = np.cos(2.0 * math.pi * doy / 365.25)
    df["trend_idx"] = np.arange(len(df), dtype=float)

    valid = df.dropna(subset=["lag_1", "lag_7", "lag_14"]).reset_index(drop=True)
    X = valid[FEATURE_COLUMNS].astype(float)
    y = valid["clean_qty"].astype(float)
    return X, y


def build_single_step_features(
    history_values: List[float], target_date: pd.Timestamp, trend_idx: int
) -> pd.DataFrame:
    """Build one feature row for autoregressive multi-step forecasting."""
    n = len(history_values)
    lag_1 = history_values[-1] if n >= 1 else 0.0
    lag_7 = history_values[-7] if n >= 7 else float(np.mean(history_values))
    lag_14 = history_values[-14] if n >= 14 else float(np.mean(history_values))

    last_7 = history_values[-7:] if n >= 7 else history_values
    last_14 = history_values[-14:] if n >= 14 else history_values

    rolling_mean_7 = float(np.mean(last_7)) if last_7 else 0.0
    rolling_mean_14 = float(np.mean(last_14)) if last_14 else 0.0
    rolling_std_7 = float(np.std(last_7, ddof=1)) if len(last_7) > 1 else 0.0

    dow = target_date.day_of_week
    doy = target_date.day_of_year

    row = {
        "lag_1": lag_1,
        "lag_7": lag_7,
        "lag_14": lag_14,
        "rolling_mean_7": rolling_mean_7,
        "rolling_mean_14": rolling_mean_14,
        "rolling_std_7": rolling_std_7,
        "day_of_week": float(dow),
        "is_weekend": float(1 if dow >= 5 else 0),
        "day_of_month": float(target_date.day),
        "month": float(target_date.month),
        "sin_doy": math.sin(2.0 * math.pi * doy / 365.25),
        "cos_doy": math.cos(2.0 * math.pi * doy / 365.25),
        "trend_idx": float(trend_idx),
    }
    return pd.DataFrame([row], columns=FEATURE_COLUMNS)
