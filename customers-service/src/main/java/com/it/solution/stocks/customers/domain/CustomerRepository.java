package com.it.solution.stocks.customers.domain;

import java.util.UUID;

import org.springframework.data.cassandra.repository.CassandraRepository;

public interface CustomerRepository extends CassandraRepository<Customer, UUID> {
}
