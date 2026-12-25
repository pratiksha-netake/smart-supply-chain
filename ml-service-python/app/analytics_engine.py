"""
Advanced Supply-Chain Analytics:
  1. ABC-XYZ Inventory Segmentation (Revenue Contribution × Demand Volatility)
  2. Unsupervised Demand Anomaly Detection (Isolation Forest + Modified Z-Score)
"""

from __future__ import annotations

from typing import Dict, List

import numpy as np
from sklearn.ensemble import IsolationForest

from .schemas import (
    AbcXyzItemResult,
    AbcXyzRequest,
    AbcXyzResponse,
    AnomalyRecord,
    AnomalyRequest,
    AnomalyResponse,
)

POLICY_MAP: Dict[str, str] = {
    "AX": "Automated JIT replenishment; tight safety buffer, high service level (98%)",
    "AY": "ML seasonal forecasting + dynamic ROP; review weekly",
    "AZ": "High-value erratic demand: maintain buffer stock + supplier SLA priority",
    "BX": "Standard automated EOQ / dynamic ROP replenishment",
    "BY": "Periodic ML forecast review + moderate safety stock",
    "BZ": "Order on demand or conservative dynamic buffer to prevent dead stock",
    "CX": "Bulk periodic replenishment to minimize ordering overhead",
    "CY": "Automated low-touch reorder alerts with standard thresholds",
    "CZ": "Make-to-order / drop-ship candidate; minimize holding inventory",
}


def compute_abc_xyz(req: AbcXyzRequest) -> AbcXyzResponse:
    if not req.products:
        return AbcXyzResponse(items=[], matrix_counts={})

    enriched = []
    for p in req.products:
        arr = np.array(p.daily_quantities, dtype=float) if p.daily_quantities else np.array([0.0])
        total_units = float(np.sum(arr))
        total_rev = total_units * float(p.unit_price)
        mean_q = float(np.mean(arr))
        std_q = float(np.std(arr))
        cv = (std_q / mean_q) if mean_q > 0.01 else 1.0
        enriched.append((p, total_rev, cv))

    enriched.sort(key=lambda x: x[1], reverse=True)
    grand_total_rev = sum(x[1] for x in enriched) or 1.0

    results: List[AbcXyzItemResult] = []
    matrix_counts: Dict[str, int] = {}
    cumulative = 0.0

    for p, rev, cv in enriched:
        share = (rev / grand_total_rev) * 100.0
        cumulative += share

        if cumulative <= 80.0 or len(results) == 0:
            abc = "A"
        elif cumulative <= 95.0:
            abc = "B"
        else:
            abc = "C"

        if cv < 0.35:
            xyz = "X"
        elif cv < 0.70:
            xyz = "Y"
        else:
            xyz = "Z"

        segment = f"{abc}{xyz}"
        matrix_counts[segment] = matrix_counts.get(segment, 0) + 1

        results.append(
            AbcXyzItemResult(
                product_id=p.product_id,
                sku=p.sku,
                product_name=p.product_name,
                category=p.category,
                total_revenue=round(rev, 2),
                revenue_share_pct=round(share, 2),
                cumulative_revenue_pct=round(min(100.0, cumulative), 2),
                demand_cv=round(cv, 3),
                abc_class=abc,
                xyz_class=xyz,
                matrix_segment=segment,
                recommended_policy=POLICY_MAP.get(segment, "Standard dynamic ROP"),
            )
        )

    return AbcXyzResponse(items=results, matrix_counts=matrix_counts)


def detect_sales_anomalies(req: AnomalyRequest) -> AnomalyResponse:
    anomalies: List[AnomalyRecord] = []
    total_points = 0

    for prod in req.products:
        if len(prod.sales) < 14:
            continue
        vals = np.array([float(s.quantity) for s in prod.sales], dtype=float)
        total_points += len(vals)

        median = float(np.median(vals))
        mad = float(np.median(np.abs(vals - median)))
        std = float(np.std(vals))
        scale = (1.4826 * mad) if mad > 0.1 else (std if std > 0.1 else 1.0)

        # Combine IsolationForest with Modified Z-score for high-precision anomaly detection
        iso = IsolationForest(contamination=0.03, random_state=42)
        iso_flags = iso.fit_predict(vals.reshape(-1, 1))

        for idx, pt in enumerate(prod.sales):
            z = (float(pt.quantity) - median) / scale
            if (iso_flags[idx] == -1 and abs(z) >= 2.6) or abs(z) >= 3.2:
                anomaly_type = "DEMAND_SPIKE" if z > 0 else "DEMAND_DROP"
                severity = "HIGH" if abs(z) >= 4.0 else "MEDIUM"
                anomalies.append(
                    AnomalyRecord(
                        product_id=prod.product_id,
                        sku=prod.sku,
                        product_name=prod.product_name,
                        sale_date=pt.sale_date,
                        actual_qty=round(float(pt.quantity), 2),
                        expected_qty=round(median, 2),
                        z_score=round(float(z), 2),
                        anomaly_type=anomaly_type,
                        severity=severity,
                    )
                )

    anomalies.sort(key=lambda a: (a.sale_date, abs(a.z_score)), reverse=True)
    return AnomalyResponse(anomalies=anomalies[:50], total_scanned_points=total_points)
