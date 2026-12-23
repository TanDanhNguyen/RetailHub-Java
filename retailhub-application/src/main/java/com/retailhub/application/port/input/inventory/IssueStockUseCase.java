package com.retailhub.application.port.input.inventory;

import com.retailhub.application.dto.inventory.IssueStockCommand;
import com.retailhub.application.dto.inventory.StockMovementResult;

public interface IssueStockUseCase {
    StockMovementResult issue(IssueStockCommand command);
}