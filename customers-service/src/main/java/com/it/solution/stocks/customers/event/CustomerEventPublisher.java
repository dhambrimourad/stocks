package com.it.solution.stocks.customers.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventPublisher {

	public static final String TOPIC = "customer-events";

	private final KafkaTemplate<String, CustomerEvent> kafkaTemplate;

	public CustomerEventPublisher(KafkaTemplate<String, CustomerEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public void publish(CustomerEvent event) {
		kafkaTemplate.send(TOPIC, event.customerId().toString(), event);
	}
}
