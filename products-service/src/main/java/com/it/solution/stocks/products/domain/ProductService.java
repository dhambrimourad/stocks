package com.it.solution.stocks.products.domain;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Service;

import com.it.solution.stocks.products.event.ProductEvent;
import com.it.solution.stocks.products.event.ProductEventPublisher;
import com.it.solution.stocks.products.event.ProductEventType;

@Service
public class ProductService {

	private final ProductRepository repository;
	private final ProductStockManager stockManager;
	private final ProductEventPublisher eventPublisher;

	public ProductService(ProductRepository repository, ProductStockManager stockManager,
			ProductEventPublisher eventPublisher) {
		this.repository = repository;
		this.stockManager = stockManager;
		this.eventPublisher = eventPublisher;
	}

	public Product create(Product product) {
		product.setId(UUID.randomUUID());
		Product saved = repository.save(product);
		eventPublisher.publish(new ProductEvent(ProductEventType.CREATED, saved.getId(), saved.getName(), saved.getQuantity()));
		return saved;
	}

	public Product get(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	public List<Product> findAll() {
		return StreamSupport.stream(repository.findAll().spliterator(), false).toList();
	}

	public Product update(UUID id, Product update) {
		Product existing = get(id);
		existing.setName(update.getName());
		existing.setQuantity(update.getQuantity());
		Product saved = repository.save(existing);
		eventPublisher.publish(new ProductEvent(ProductEventType.UPDATED, saved.getId(), saved.getName(), saved.getQuantity()));
		return saved;
	}

	public void delete(UUID id) {
		Product existing = get(id);
		repository.deleteById(id);
		eventPublisher.publish(new ProductEvent(ProductEventType.DELETED, existing.getId(), existing.getName(), existing.getQuantity()));
	}

	/**
	 * Atomically reserves stock via a Cassandra lightweight transaction so it
	 * is safe to call concurrently from multiple order sagas.
	 */
	public boolean reserveStock(UUID productId, int quantity) {
		return stockManager.reserve(productId, quantity);
	}

	public void releaseStock(UUID productId, int quantity) {
		stockManager.release(productId, quantity);
	}
}
