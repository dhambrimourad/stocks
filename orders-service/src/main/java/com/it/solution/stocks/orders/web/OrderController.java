package com.it.solution.stocks.orders.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.it.solution.stocks.orders.domain.Order;
import com.it.solution.stocks.orders.domain.OrderByCustomer;
import com.it.solution.stocks.orders.domain.OrderService;
import com.it.solution.stocks.orders.domain.OrderService.OrderItemRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService service;

	public OrderController(OrderService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Order create(@Valid @RequestBody CreateOrderRequest request) {
		List<OrderItemRequest> items = request.items().stream()
				.map(item -> new OrderItemRequest(item.productId(), item.quantity()))
				.toList();
		return service.createOrder(request.customerId(), items);
	}

	@GetMapping("/{id}")
	public Order get(@PathVariable UUID id) {
		return service.get(id);
	}

	@GetMapping("/customer/{customerId}")
	public List<OrderByCustomer> listByCustomer(@PathVariable UUID customerId) {
		return service.findByCustomer(customerId);
	}
}
