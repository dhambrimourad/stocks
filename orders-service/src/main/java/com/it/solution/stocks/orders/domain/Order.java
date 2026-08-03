package com.it.solution.stocks.orders.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.CassandraType.Name;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("orders")
public class Order {

	@PrimaryKey
	private UUID id;

	@Column("customer_id")
	private UUID customerId;

	@CassandraType(type = Name.LIST, typeArguments = Name.UDT, userTypeName = "order_item")
	private List<OrderItem> items;

	private OrderStatus status;

	@Column("created_at")
	private Instant createdAt;

	public Order() {
	}

	public Order(UUID id, UUID customerId, List<OrderItem> items, OrderStatus status, Instant createdAt) {
		this.id = id;
		this.customerId = customerId;
		this.items = items;
		this.status = status;
		this.createdAt = createdAt;
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public UUID getCustomerId() {
		return customerId;
	}

	public void setCustomerId(UUID customerId) {
		this.customerId = customerId;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}
