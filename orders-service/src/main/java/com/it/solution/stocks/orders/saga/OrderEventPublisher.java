package com.it.solution.stocks.orders.saga;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

	public static final String TOPIC = "order-events";

	private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

	public OrderEventPublisher(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public void publish(OrderEvent event) {
		kafkaTemplate.send(TOPIC, event.orderId().toString(), event);
	}
}
