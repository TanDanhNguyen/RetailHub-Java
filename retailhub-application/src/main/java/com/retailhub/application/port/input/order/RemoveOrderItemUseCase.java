package com.retailhub.application.port.input.order;

import com.retailhub.application.dto.command.order.RemoveOrderItemCommand;
import com.retailhub.application.dto.response.order.OrderResponse;

public interface RemoveOrderItemUseCase {

    OrderResponse removeItem(RemoveOrderItemCommand command);
}