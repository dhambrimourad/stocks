package com.it.solution.stocks.orders.saga;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.it.solution.stocks.orders.domain.OrderService;

/**
 * Consumes products-service's replies on the shared "order-events" topic.
 * ORDER_REQUESTED / ORDER_CONFIRMED / ORDER_REJECTED are this service's own
 * messages echoed back and are ignored.
 */
@Component
public class StockReservationSagaListener {

	private final OrderService orderService;

	public StockReservationSagaListener(OrderService orderService) {
		this.orderService = orderService;
	}

	@KafkaListener(topics = OrderEventPublisher.TOPIC, groupId = "orders-service")
	public void onOrderEvent(OrderEvent event) {
		if (event.type() == OrderEventType.STOCK_RESERVATION_RESULT) {
			orderService.handleStockReservationResult(event);
		}
	}
}
