package com.it.solution.stocks.orders.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.it.solution.stocks.orders.saga.OrderEventPublisher;

@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic orderEventsTopic() {
		return TopicBuilder.name(OrderEventPublisher.TOPIC)
				.partitions(3)
				.replicas(1)
				.build();
	}
}
