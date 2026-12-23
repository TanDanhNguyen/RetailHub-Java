package com.retailhub.application.port.input.order;

import com.retailhub.application.dto.response.order.OrderResponse;

public interface ConfirmOrderUseCase {

    OrderResponse confirmOrder(Long orderId);
}