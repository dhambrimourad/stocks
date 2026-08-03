package com.it.solution.stocks.orders.web;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
		@NotNull UUID customerId,
		@NotEmpty @Valid List<Item> items) {

	public record Item(@NotNull UUID productId, @Min(1) int quantity) {
	}
}
