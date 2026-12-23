package com.retailhub.application.port.input.inventory;

import com.retailhub.application.dto.inventory.AdjustStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResult;

public interface AdjustStockUseCase {
    StockMovementResult adjust(AdjustStockCommand command);
}