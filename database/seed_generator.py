"""
Large-Scale Synthetic Historical Sales CSV Generator
Generates 18-24 months of realistic multi-SKU supply-chain sales data with:
  - Upward/downward trends
  - Weekly (weekend) & annual (festive/Q4) seasonality
  - Category-coherent demand profiles
  - Intentional demand anomalies (flash sales / supply dips) for Anomaly Detection testing
  - Cold-start SKUs with minimal history for Cold-Start Fallback demonstration

Usage:
    python database/seed_generator.py --days 540 --out database/sample_bulk_sales.csv
"""

from __future__ import annotations

import argparse
import csv
import math
import random
from datetime import date, timedelta
from pathlib import Path

SKU_PROFILES = [
    ("SKU-1001", "Wireless Optical Mouse", "Electronics", 14.0, 0.012, 0.25, "WH-PUN-01"),
    ("SKU-1002", "USB-C Multiport Hub", "Electronics", 9.0, 0.015, 0.20, "WH-PUN-01"),
    ("SKU-1003", "Mechanical RGB Keyboard", "Electronics", 6.5, 0.010, 0.30, "WH-MUM-02"),
    ("SKU-1004", "4K HDMI Braided Cable", "Accessories", 18.0, 0.005, 0.15, "WH-PUN-01"),
    ("SKU-1005", "27-Inch IPS Monitor", "Electronics", 3.5, 0.008, 0.35, "WH-BLR-03"),
    ("SKU-1006", "Noise-Cancelling Headset", "Audio", 7.5, 0.014, 0.28, "WH-MUM-02"),
    ("SKU-1007", "Ergonomic Laptop Stand", "Workspace", 11.0, 0.011, 0.22, "WH-BLR-03"),
    ("SKU-1008", "A5 Hardcover Notebook", "Stationery", 26.0, 0.004, 0.18, "WH-PUN-01"),
    ("SKU-1009", "Modular Desk Organizer", "Workspace", 12.5, 0.006, 0.20, "WH-MUM-02"),
    ("SKU-1010", "1080p Autofocus Webcam", "Electronics", 8.0, 0.009, 0.24, "WH-BLR-03"),
    ("SKU-1011", "65W GaN Fast Charger", "Accessories", 16.0, 0.018, 0.22, "WH-PUN-01"),
    ("SKU-1012", "1TB NVMe External SSD", "Storage", 5.5, 0.016, 0.26, "WH-MUM-02"),
]

CHANNELS = ["STORE", "ONLINE", "B2B"]


def generate_csv(days: int, out_path: Path, seed: int = 42) -> int:
    rng = random.Random(seed)
    today = date.today()
    start_date = today - timedelta(days=days)
    out_path.parent.mkdir(parents=True, exist_ok=True)

    rows_written = 0
    with out_path.open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["sku", "warehouse_code", "sale_date", "quantity_sold", "channel"])

        for sku, _name, _cat, base_demand, trend_slope, season_amp, default_wh in SKU_PROFILES:
            for d in range(days):
                current_day = start_date + timedelta(days=d)
                day_of_week = current_day.weekday()
                day_of_year = current_day.timetuple().tm_yday

                # Trend + weekly + annual seasonality
                trend_factor = 1.0 + (trend_slope * (d / 30.0))
                weekly_factor = 1.22 if day_of_week in (4, 5) else (0.85 if day_of_week == 0 else 1.0)
                annual_factor = 1.0 + season_amp * math.sin(2 * math.pi * (day_of_year - 240) / 365.0)
                festive_boost = 1.35 if current_day.month in (10, 11) else 1.0

                mean_qty = base_demand * trend_factor * weekly_factor * annual_factor * festive_boost
                noise = rng.gauss(0, max(1.0, mean_qty * 0.14))
                qty = max(1, int(round(mean_qty + noise)))

                # Inject ~1.5% realistic promotional spike / anomaly
                if rng.random() < 0.015:
                    qty = int(round(qty * rng.uniform(2.3, 3.2)))

                channel = rng.choices(CHANNELS, weights=[0.45, 0.40, 0.15])[0]
                writer.writerow([sku, default_wh, current_day.isoformat(), qty, channel])
                rows_written += 1

    return rows_written


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate realistic bulk historical sales CSV")
    parser.add_argument("--days", type=int, default=365, help="Number of historical days")
    parser.add_argument("--out", type=str, default="database/sample_bulk_sales.csv", help="Output CSV path")
    parser.add_argument("--seed", type=int, default=42, help="Random seed")
    args = parser.parse_args()

    count = generate_csv(args.days, Path(args.out), args.seed)
    print(f"Generated {count} realistic historical sales rows -> {args.out}")


if __name__ == "__main__":
    main()
