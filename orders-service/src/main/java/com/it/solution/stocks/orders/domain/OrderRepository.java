package com.it.solution.stocks.orders.domain;

import java.util.UUID;

import org.springframework.data.cassandra.repository.CassandraRepository;

public interface OrderRepository extends CassandraRepository<Order, UUID> {
}
