package com.it.solution.stocks.customers.domain;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;

import com.it.solution.stocks.customers.event.CustomerEvent;
import com.it.solution.stocks.customers.event.CustomerEventPublisher;
import com.it.solution.stocks.customers.event.CustomerEventType;

@Service
public class CustomerService {

	private final CustomerRepository repository;
	private final CustomerEventPublisher eventPublisher;

	public CustomerService(CustomerRepository repository, CustomerEventPublisher eventPublisher) {
		this.repository = repository;
		this.eventPublisher = eventPublisher;
	}

	public Customer create(Customer customer) {
		customer.setId(UUID.randomUUID());
		Customer saved = repository.save(customer);
		eventPublisher.publish(new CustomerEvent(CustomerEventType.CREATED, saved.getId(), saved.getName(), saved.getEmail()));
		return saved;
	}

	public Customer get(UUID id) {
		return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
	}

	public List<Customer> findAll() {
		return StreamSupport.stream(repository.findAll().spliterator(), false).toList();
	}

	public Customer update(UUID id, Customer update) {
		Customer existing = get(id);
		existing.setName(update.getName());
		existing.setAddress(update.getAddress());
		existing.setPhoneNumber(update.getPhoneNumber());
		existing.setEmail(update.getEmail());
		Customer saved = repository.save(existing);
		eventPublisher.publish(new CustomerEvent(CustomerEventType.UPDATED, saved.getId(), saved.getName(), saved.getEmail()));
		return saved;
	}

	public void delete(UUID id) {
		Customer existing = get(id);
		repository.deleteById(id);
		eventPublisher.publish(new CustomerEvent(CustomerEventType.DELETED, existing.getId(), existing.getName(), existing.getEmail()));
	}
}
