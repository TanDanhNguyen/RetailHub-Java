package com.retailhub.application.port.input.order;

import com.retailhub.application.dto.command.order.CreateOrderCommand;
import com.retailhub.application.dto.response.order.OrderResponse;

public interface CreateOrderUseCase {

    OrderResponse createOrder(CreateOrderCommand command);
}