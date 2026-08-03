package com.it.solution.stocks.customers.event;

import java.util.UUID;

public record CustomerEvent(
		CustomerEventType type,
		UUID customerId,
		String name,
		String email) {
}
