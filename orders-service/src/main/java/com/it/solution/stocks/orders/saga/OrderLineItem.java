package com.it.solution.stocks.orders.saga;

import java.util.UUID;

import com.it.solution.stocks.orders.domain.OrderItemStatus;

public record OrderLineItem(UUID productId, int quantity, OrderItemStatus status) {
}
