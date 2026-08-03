package com.it.solution.stocks.products.event;

import java.util.UUID;

public record ProductEvent(
		ProductEventType type,
		UUID productId,
		String name,
		int quantity) {
}
