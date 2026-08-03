package com.it.solution.stocks.orders.domain;

import java.util.List;
import java.util.UUID;

import org.springframework.data.cassandra.repository.MapIdCassandraRepository;

public interface OrderByCustomerRepository extends MapIdCassandraRepository<OrderByCustomer> {

	List<OrderByCustomer> findByCustomerId(UUID customerId);
}
