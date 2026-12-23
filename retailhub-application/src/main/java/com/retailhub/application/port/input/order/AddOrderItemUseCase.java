package com.retailhub.application.port.input.order;

import com.retailhub.application.dto.command.order.AddOrderItemCommand;
import com.retailhub.application.dto.response.order.OrderResponse;

public interface AddOrderItemUseCase {

    OrderResponse addItem(AddOrderItemCommand command);
}