package com.retailhub.application.port.input.inventory;

import com.retailhub.application.dto.inventory.ReceiveStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResult;

public interface ReceiveStockUseCase {
    StockMovementResult receive(ReceiveStockCommand command);
}