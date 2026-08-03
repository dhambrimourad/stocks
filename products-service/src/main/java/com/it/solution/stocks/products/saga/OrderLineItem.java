package com.it.solution.stocks.products.saga;

import java.util.UUID;

public record OrderLineItem(UUID productId, int quantity, OrderItemStatus status) {
}
