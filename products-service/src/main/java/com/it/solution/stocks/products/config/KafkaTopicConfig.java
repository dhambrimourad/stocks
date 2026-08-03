package com.it.solution.stocks.products.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.it.solution.stocks.products.event.ProductEventPublisher;

@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic productEventsTopic() {
		return TopicBuilder.name(ProductEventPublisher.TOPIC)
				.partitions(3)
				.replicas(1)
				.build();
	}
}
