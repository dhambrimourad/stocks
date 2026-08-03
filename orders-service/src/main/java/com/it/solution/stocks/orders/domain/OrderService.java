package com.it.solution.stocks.orders.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.it.solution.stocks.orders.saga.OrderEvent;
import com.it.solution.stocks.orders.saga.OrderEventPublisher;
import com.it.solution.stocks.orders.saga.OrderEventType;
import com.it.solution.stocks.orders.saga.OrderLineItem;

@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final OrderRepository orderRepository;
	private final OrderByCustomerRepository orderByCustomerRepository;
	private final OrderEventPublisher eventPublisher;

	public OrderService(OrderRepository orderRepository, OrderByCustomerRepository orderByCustomerRepository,
			OrderEventPublisher eventPublisher) {
		this.orderRepository = orderRepository;
		this.orderByCustomerRepository = orderByCustomerRepository;
		this.eventPublisher = eventPublisher;
	}

	public Order createOrder(UUID customerId, List<OrderItemRequest> requestedItems) {
		UUID orderId = UUID.randomUUID();
		Instant createdAt = Instant.now();

		List<OrderItem> items = requestedItems.stream()
				.map(request -> new OrderItem(request.productId(), request.quantity(), OrderItemStatus.PENDING))
				.toList();

		Order order = new Order(orderId, customerId, items, OrderStatus.PENDING, createdAt);
		orderRepository.save(order);
		orderByCustomerRepository.save(new OrderByCustomer(customerId, createdAt, orderId, OrderStatus.PENDING));

		eventPublisher.publish(new OrderEvent(
				OrderEventType.ORDER_REQUESTED,
				orderId,
				customerId,
				toLineItems(items),
				null, null, null));

		return order;
	}

	public Order get(UUID id) {
		return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
	}

	public List<OrderByCustomer> findByCustomer(UUID customerId) {
		return orderByCustomerRepository.findByCustomerId(customerId);
	}

	/**
	 * Applies a STOCK_RESERVATION_RESULT reply from products-service to the
	 * matching line item, then, once every item has been resolved, transitions
	 * the order to CONFIRMED or REJECTED. Relies on order-events being keyed by
	 * orderId so Kafka delivers all replies for one order to the same partition
	 * in order.
	 */
	public void handleStockReservationResult(OrderEvent event) {
		Order order = orderRepository.findById(event.orderId()).orElse(null);
		if (order == null) {
			log.warn("Received stock reservation result for unknown order {}", event.orderId());
			return;
		}
		if (order.getStatus() != OrderStatus.PENDING) {
			return;
		}

		for (OrderItem item : order.getItems()) {
			if (item.getProductId().equals(event.productId())) {
				item.setStatus(Boolean.TRUE.equals(event.reserved()) ? OrderItemStatus.RESERVED : OrderItemStatus.INSUFFICIENT);
			}
		}

		boolean anyPending = order.getItems().stream().anyMatch(item -> item.getStatus() == OrderItemStatus.PENDING);
		if (anyPending) {
			orderRepository.save(order);
			return;
		}

		boolean allReserved = order.getItems().stream().allMatch(item -> item.getStatus() == OrderItemStatus.RESERVED);
		order.setStatus(allReserved ? OrderStatus.CONFIRMED : OrderStatus.REJECTED);
		orderRepository.save(order);
		orderByCustomerRepository.save(new OrderByCustomer(order.getCustomerId(), order.getCreatedAt(), order.getId(), order.getStatus()));

		if (allReserved) {
			eventPublisher.publish(new OrderEvent(OrderEventType.ORDER_CONFIRMED, order.getId(), null, null, null, null, null));
		} else {
			eventPublisher.publish(new OrderEvent(
					OrderEventType.ORDER_REJECTED,
					order.getId(),
					order.getCustomerId(),
					toLineItems(order.getItems()),
					null, null, null));
		}
	}

	private List<OrderLineItem> toLineItems(List<OrderItem> items) {
		return items.stream()
				.map(item -> new OrderLineItem(item.getProductId(), item.getQuantity(), item.getStatus()))
				.toList();
	}

	public record OrderItemRequest(UUID productId, int quantity) {
	}
}
