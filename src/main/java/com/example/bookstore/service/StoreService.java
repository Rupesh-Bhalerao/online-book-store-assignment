package com.example.bookstore.service;

import com.example.bookstore.entity.*;
import com.example.bookstore.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StoreService {
	private final UserRepository users;
	private final BookRepository books;
	private final CategoryRepository categories;
	private final CartItemRepository cartItems;
	private final OrderRepository orders;
	private final PasswordEncoder encoder;

	public StoreService(UserRepository users, BookRepository books, CategoryRepository categories,
			CartItemRepository cartItems, OrderRepository orders, PasswordEncoder encoder) {
		this.users = users;
		this.books = books;
		this.categories = categories;
		this.cartItems = cartItems;
		this.orders = orders;
		this.encoder = encoder;
	}

	public User register(String name, String email, String password) {
		if (name == null || name.isBlank())
			throw new IllegalArgumentException("Name is required");
		if (email == null || email.isBlank())
			throw new IllegalArgumentException("Email is required");
		if (password == null || password.length() < 6)
			throw new IllegalArgumentException("Password must be at least 6 characters");
		if (users.findByEmail(email.trim().toLowerCase()).isPresent()) {
			throw new IllegalArgumentException("Email already registered");
		}
		User user = new User();
		user.setName(name.trim());
		user.setEmail(email.trim().toLowerCase());
		user.setPassword(encoder.encode(password));
		return users.save(user);
	}

	public User login(String email, String password) {
		User user = users.findByEmail(email == null ? "" : email.trim().toLowerCase())
				.orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
		if (!encoder.matches(password == null ? "" : password, user.getPassword())) {
			throw new IllegalArgumentException("Invalid email or password");
		}
		return user;
	}

	public List<Book> books(String query, Long categoryId) {
		if (categoryId != null)
			return books.findByCategoryId(categoryId);
		if (query != null && !query.isBlank()) {
			return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query.trim(), query.trim());
		}
		return books.findAll();
	}

	public Book book(Long id) {
		return books.findById(id).orElseThrow(() -> new IllegalArgumentException("Book not found"));
	}

	public List<Category> categories() {
		return categories.findAll();
	}

	private User requireUser(Long userId) {
		if (userId == null)
			throw new IllegalStateException("Please login first");
		return users.findById(userId)
				.orElseThrow(() -> new IllegalStateException("User session is invalid. Please login again"));
	}

	@Transactional
	public void addCart(Long userId, Long bookId, int quantity) {
		User user = requireUser(userId);
		Book book = book(bookId);
		if (book.getStock() <= 0)
			throw new IllegalStateException("This book is out of stock");
		int requested = Math.max(1, quantity);
		CartItem item = cartItems.findByUserIdAndBookId(userId, bookId).orElse(new CartItem(user, book, 0));
		int newQuantity = item.getQuantity() + requested;
		if (newQuantity > book.getStock())
			throw new IllegalStateException("Only " + book.getStock() + " copies are available");
		item.setQuantity(newQuantity);
		cartItems.save(item);
	}

	public List<CartItem> cart(Long userId) {
		requireUser(userId);
		return cartItems.findByUserId(userId);
	}

	@Transactional
	public void updateCart(Long userId, Long itemId, int quantity) {
		requireUser(userId);
		CartItem item = cartItems.findById(itemId)
				.orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
		if (!item.getUser().getId().equals(userId))
			throw new IllegalArgumentException("Invalid cart item");
		if (quantity < 1) {
			cartItems.delete(item);
			return;
		}
		if (quantity > item.getBook().getStock())
			throw new IllegalArgumentException("Only " + item.getBook().getStock() + " copies are available");
		item.setQuantity(quantity);
		cartItems.save(item);
	}

	@Transactional
	public void removeCart(Long userId, Long itemId) {
		requireUser(userId);
		CartItem item = cartItems.findById(itemId)
				.orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
		if (!item.getUser().getId().equals(userId))
			throw new IllegalArgumentException("Invalid cart item");
		cartItems.delete(item);
	}

	public BigDecimal total(Long userId) {
		return cart(userId).stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Transactional
	public Order placeOrder(Long userId, String address, String paymentMethod) {
		requireUser(userId);
		if (address == null || address.isBlank())
			throw new IllegalArgumentException("Delivery address is required");
		if (paymentMethod == null || paymentMethod.isBlank())
			throw new IllegalArgumentException("Please select a payment method");

		List<CartItem> items = cartItems.findByUserId(userId);
		if (items.isEmpty())
			throw new IllegalStateException("Your cart is empty");

		BigDecimal total = BigDecimal.ZERO;
		for (CartItem item : items) {
			Book book = item.getBook();
			if (item.getQuantity() > book.getStock()) {
				throw new IllegalStateException("Not enough stock for " + book.getTitle());
			}
			total = total.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
		}

		Order order = new Order(users.findById(userId).orElseThrow(), total, address.trim(), paymentMethod);
		for (CartItem item : items) {
			Book book = item.getBook();
			book.setStock(book.getStock() - item.getQuantity());
			books.save(book);
			order.getItems().add(new OrderItem(book, item.getQuantity(), book.getPrice()));
		}
		Order saved = orders.save(order);
		cartItems.deleteByUserId(userId);
		return saved;
	}

	public List<Order> orders(Long userId) {
		requireUser(userId);
		return orders.findByUserIdOrderByCreatedAtDesc(userId);
	}

	public Order order(Long userId, Long orderId) {
		requireUser(userId);
		return orders.findByIdAndUserId(orderId, userId)
				.orElseThrow(() -> new IllegalArgumentException("Order not found"));
	}
}
