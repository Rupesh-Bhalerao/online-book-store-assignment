package com.example.bookstore.controller;

import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.entity.Order;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import com.example.bookstore.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {
	private final BookRepository books;
	private final CategoryRepository categories;
	private final OrderRepository orders;

	public AdminApiController(BookRepository books, CategoryRepository categories, OrderRepository orders) {
		this.books = books;
		this.categories = categories;
		this.orders = orders;
	}

	@PostMapping("/books")
	public Book addBook(@RequestBody Book book) {
		return books.save(book);
	}

	@PutMapping("/books/{id}")
	public Book updateBook(@PathVariable Long id, @RequestBody Book input) {
		Book b = books.findById(id).orElseThrow();
		b.setTitle(input.getTitle());
		b.setAuthor(input.getAuthor());
		b.setPrice(input.getPrice());
		b.setStock(input.getStock());
		b.setImageUrl(input.getImageUrl());
		b.setCategory(input.getCategory());
		b.setDescription(input.getDescription());
		return books.save(b);
	}

	@DeleteMapping("/books/{id}")
	public void deleteBook(@PathVariable Long id) {
		books.deleteById(id);
	}

	@PostMapping("/categories")
	public Category addCategory(@RequestBody Category c) {
		return categories.save(c);
	}

	@PutMapping("/categories/{id}")
	public Category updateCategory(@PathVariable Long id, @RequestBody Category input) {
		Category c = categories.findById(id).orElseThrow();
		c.setName(input.getName());
		c.setDescription(input.getDescription());
		return categories.save(c);
	}

	@DeleteMapping("/categories/{id}")
	public void deleteCategory(@PathVariable Long id) {
		categories.deleteById(id);
	}

	@GetMapping("/orders")
	public List<Order> allOrders() {
		return orders.findAll();
	}

	@PutMapping("/orders/{id}/status")
	public Order updateStatus(@PathVariable Long id, @RequestParam String status) {
		Order o = orders.findById(id).orElseThrow();
		o.setStatus(status);
		return orders.save(o);
	}
}
