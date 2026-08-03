package com.it.solution.stocks.customers.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import com.it.solution.stocks.customers.event.CustomerEventPublisher;

@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic customerEventsTopic() {
		return TopicBuilder.name(CustomerEventPublisher.TOPIC)
				.partitions(3)
				.replicas(1)
				.build();
	}
}
