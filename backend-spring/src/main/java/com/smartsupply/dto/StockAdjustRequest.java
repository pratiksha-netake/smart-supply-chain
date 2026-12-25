package com.smartsupply.dto;

import jakarta.validation.constraints.NotNull;

public record StockAdjustRequest(
    @NotNull(message = "productId is required") Long productId,
    @NotNull(message = "warehouseId is required") Long warehouseId,
    @NotNull(message = "quantityDelta is required") Integer quantityDelta,
    String movementType,
    String notes
) {}