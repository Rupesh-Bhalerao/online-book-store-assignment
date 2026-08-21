package com.example.bookstore.controller;

import com.example.bookstore.entity.CartItem;
import com.example.bookstore.entity.Order;
import com.example.bookstore.service.StoreService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CartApiController {
	private final StoreService service;

	public CartApiController(StoreService service) {
		this.service = service;
	}

	private Long uid(HttpSession session) {
		Long id = (Long) session.getAttribute("userId");
		if (id == null)
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Please login first");
		return id;
	}

	@GetMapping("/cart")
	public List<CartItem> cart(HttpSession session) {
		return service.cart(uid(session));
	}

	@PostMapping("/cart/add")
	public Map<String, Object> add(@RequestParam Long bookId, @RequestParam(defaultValue = "1") int quantity,
			HttpSession session) {
		service.addCart(uid(session), bookId, quantity);
		return Map.of("message", "Book added to cart");
	}

	@PutMapping("/cart/update/{id}")
	public Map<String, Object> update(@PathVariable Long id, @RequestParam int quantity, HttpSession session) {
		service.updateCart(uid(session), id, quantity);
		return Map.of("message", "Cart updated");
	}

	@DeleteMapping("/cart/remove/{id}")
	public Map<String, Object> remove(@PathVariable Long id, HttpSession session) {
		service.removeCart(uid(session), id);
		return Map.of("message", "Item removed");
	}

	@DeleteMapping("/cart/clear")
	public Map<String, Object> clear(HttpSession session) {
		service.cart(uid(session)).forEach(item -> service.removeCart(uid(session), item.getId()));
		return Map.of("message", "Cart cleared");
	}

	@PostMapping("/orders")
	public Order order(@RequestParam String address, @RequestParam String paymentMethod, HttpSession session) {
		return service.placeOrder(uid(session), address, paymentMethod);
	}

	@GetMapping("/orders")
	public List<Order> orders(HttpSession session) {
		return service.orders(uid(session));
	}

	static class ApiException extends RuntimeException {
		private final HttpStatus status;

		ApiException(HttpStatus status, String message) {
			super(message);
			this.status = status;
		}

		public HttpStatus getStatus() {
			return status;
		}
	}
}
