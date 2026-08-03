package com.it.solution.stocks.products.saga;

import java.util.List;
import java.util.UUID;

/**
 * Single envelope shape shared by every message on the "order-events" topic.
 * Only the fields relevant to {@link #type()} are populated:
 * <ul>
 *   <li>ORDER_REQUESTED / ORDER_REJECTED: orderId, customerId, items</li>
 *   <li>STOCK_RESERVATION_RESULT: orderId, productId, quantity, reserved</li>
 *   <li>ORDER_CONFIRMED: orderId</li>
 * </ul>
 */
public record OrderEvent(
		OrderEventType type,
		UUID orderId,
		UUID customerId,
		List<OrderLineItem> items,
		UUID productId,
		Integer quantity,
		Boolean reserved) {
}
