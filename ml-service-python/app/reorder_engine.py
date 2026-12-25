"""
Dynamic Reorder Point (ROP) & Smart Replenishment Quantity Engine.
Implements Section 4.1.1 of the Stage 1 Report with statistical safety stock:
    S_safety  = max(base_safety_stock, ceil(z * sigma_D * sqrt(L)))
    ROP       = ceil((D_hat_avg * L) + S_safety)
    Q_reorder = max(0, ceil(D_hat_avg * (L + R) + S_safety - S_current))
"""

from __future__ import annotations

import math
from .schemas import ReorderDecision


def compute_reorder_decision(
    predicted_daily_demand: float,
    demand_std_daily: float,
    current_stock: int,
    lead_time_days: int,
    review_period_days: int,
    base_safety_stock: int,
    static_reorder_level: int,
    service_level_z: float = 1.645,
) -> ReorderDecision:
    d_avg = max(0.0, float(predicted_daily_demand))
    sigma_d = max(0.0, float(demand_std_daily))
    L = max(1, int(lead_time_days))
    R = max(1, int(review_period_days))

    stat_safety = math.ceil(service_level_z * sigma_d * math.sqrt(L))
    safety_stock = max(int(base_safety_stock), stat_safety)

    dynamic_rop = math.ceil((d_avg * L) + safety_stock)
    effective_rop = max(dynamic_rop, int(static_reorder_level))

    target_order_up_to = (d_avg * (L + R)) + safety_stock
    q_reorder = max(0, math.ceil(target_order_up_to - current_stock))

    days_cover = round(current_stock / d_avg, 1) if d_avg > 0.01 else 999.0
    is_low = current_stock <= effective_rop

    if current_stock == 0 or days_cover < (L * 0.5):
        priority = "CRITICAL"
    elif current_stock <= effective_rop:
        priority = "HIGH"
    elif current_stock <= int(effective_rop * 1.25):
        priority = "MEDIUM"
    else:
        priority = "LOW"

    if is_low:
        reason = (
            f"Stock ({current_stock}) <= Dynamic ROP ({effective_rop}) "
            f"[Forecast {d_avg:.1f}/day × {L}d lead + {safety_stock} safety]. "
            f"Est. cover: {days_cover} days. Recommend ordering {q_reorder} units."
        )
    else:
        reason = (
            f"Healthy buffer: {current_stock} units cover ~{days_cover} days "
            f"(Dynamic ROP: {effective_rop}, Lead Time: {L}d)."
        )

    return ReorderDecision(
        dynamic_rop=effective_rop,
        computed_safety_stock=safety_stock,
        recommended_reorder_qty=q_reorder if is_low else 0,
        low_stock_alert=is_low,
        priority=priority,
        days_of_stock_cover=days_cover,
        reason=reason,
    )
