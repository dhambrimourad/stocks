package com.it.solution.stocks.products.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProductEventPublisher {

	public static final String TOPIC = "product-events";

	private final KafkaTemplate<String, ProductEvent> kafkaTemplate;

	public ProductEventPublisher(KafkaTemplate<String, ProductEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public void publish(ProductEvent event) {
		kafkaTemplate.send(TOPIC, event.productId().toString(), event);
	}
}
