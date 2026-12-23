package com.retailhub.application.port.input.order;

import com.retailhub.application.dto.response.order.OrderResponse;

import java.util.List;

public interface GetCustomerOrdersUseCase {

    List<OrderResponse> getCustomerOrders(Long customerId);
}