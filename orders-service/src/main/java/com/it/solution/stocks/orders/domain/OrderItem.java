package com.it.solution.stocks.orders.domain;

import java.util.UUID;

import org.springframework.data.cassandra.core.mapping.UserDefinedType;

@UserDefinedType("order_item")
public class OrderItem {

	private UUID productId;
	private int quantity;
	private OrderItemStatus status;

	public OrderItem() {
	}

	public OrderItem(UUID productId, int quantity, OrderItemStatus status) {
		this.productId = productId;
		this.quantity = quantity;
		this.status = status;
	}

	public UUID getProductId() {
		return productId;
	}

	public void setProductId(UUID productId) {
		this.productId = productId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public OrderItemStatus getStatus() {
		return status;
	}

	public void setStatus(OrderItemStatus status) {
		this.status = status;
	}
}
