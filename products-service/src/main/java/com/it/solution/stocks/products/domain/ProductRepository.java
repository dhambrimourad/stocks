package com.it.solution.stocks.products.domain;

import java.util.UUID;

import org.springframework.data.cassandra.repository.CassandraRepository;

public interface ProductRepository extends CassandraRepository<Product, UUID> {
}
