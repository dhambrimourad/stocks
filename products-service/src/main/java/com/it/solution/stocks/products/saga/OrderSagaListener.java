package com.it.solution.stocks.products.saga;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.it.solution.stocks.products.domain.ProductService;

/**
 * Reacts to the order saga choreographed over "order-events":
 * <ul>
 *   <li>ORDER_REQUESTED: try to reserve stock for each line item and report
 *       the outcome back as STOCK_RESERVATION_RESULT.</li>
 *   <li>ORDER_REJECTED: release stock for any item that had been reserved
 *       (compensating action).</li>
 * </ul>
 * ORDER_CONFIRMED and STOCK_RESERVATION_RESULT messages (its own replies,
 * echoed back on the shared topic) are ignored.
 */
@Component
public class OrderSagaListener {

	private static final Logger log = LoggerFactory.getLogger(OrderSagaListener.class);
	private static final String TOPIC = "order-events";

	private final ProductService productService;
	private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

	public OrderSagaListener(ProductService productService, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
		this.productService = productService;
		this.kafkaTemplate = kafkaTemplate;
	}

	@KafkaListener(topics = TOPIC, groupId = "products-service")
	public void onOrderEvent(OrderEvent event) {
		switch (event.type()) {
			case ORDER_REQUESTED -> handleOrderRequested(event);
			case ORDER_REJECTED -> handleOrderRejected(event);
			default -> {
				// STOCK_RESERVATION_RESULT / ORDER_CONFIRMED are not relevant here.
			}
		}
	}

	private void handleOrderRequested(OrderEvent event) {
		for (OrderLineItem item : event.items()) {
			boolean reserved = productService.reserveStock(item.productId(), item.quantity());
			if (!reserved) {
				log.info("Insufficient stock for product {} (order {})", item.productId(), event.orderId());
			}
			OrderEvent result = new OrderEvent(
					OrderEventType.STOCK_RESERVATION_RESULT,
					event.orderId(),
					null,
					null,
					item.productId(),
					item.quantity(),
					reserved);
			kafkaTemplate.send(TOPIC, event.orderId().toString(), result);
		}
	}

	private void handleOrderRejected(OrderEvent event) {
		for (OrderLineItem item : event.items()) {
			if (item.status() == OrderItemStatus.RESERVED) {
				productService.releaseStock(item.productId(), item.quantity());
			}
		}
	}
}
