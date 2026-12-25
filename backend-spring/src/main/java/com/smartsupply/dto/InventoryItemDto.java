package com.smartsupply.dto;

import java.time.LocalDateTime;

public record InventoryItemDto(
    Long inventoryId,
    Long productId,
    String sku,
    String productName,
    String category,
    Long warehouseId,
    String warehouseCode,
    String warehouseName,
    Integer availableQty,
    Integer totalProductQty,
    Integer reorderLevel,
    Integer dynamicRop,
    Integer buffer,
    boolean lowStock,
    String abcXyz,
    LocalDateTime lastUpdated
) {}