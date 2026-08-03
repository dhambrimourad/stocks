package com.it.solution.stocks.orders.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

/**
 * Denormalized read model for "orders placed by a customer" queries, since
 * Cassandra cannot efficiently filter the {@code orders} table by customer.
 * Kept in sync by {@link OrderService} alongside the primary orders table.
 */
@Table("orders_by_customer")
public class OrderByCustomer {

	@PrimaryKeyColumn(name = "customer_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
	private UUID customerId;

	@PrimaryKeyColumn(name = "created_at", ordinal = 1, type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
	private Instant createdAt;

	@PrimaryKeyColumn(name = "order_id", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
	private UUID orderId;

	@Column("status")
	private OrderStatus status;

	public OrderByCustomer() {
	}

	public OrderByCustomer(UUID customerId, Instant createdAt, UUID orderId, OrderStatus status) {
		this.customerId = customerId;
		this.createdAt = createdAt;
		this.orderId = orderId;
		this.status = status;
	}

	public UUID getCustomerId() {
		return customerId;
	}

	public void setCustomerId(UUID customerId) {
		this.customerId = customerId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public UUID getOrderId() {
		return orderId;
	}

	public void setOrderId(UUID orderId) {
		this.orderId = orderId;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}
}
