package com.example.bookstore.controller;

import com.example.bookstore.entity.*;
import com.example.bookstore.service.StoreService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class BookApiController {
	private final StoreService s;

	public BookApiController(StoreService s) {
		this.s = s;
	}

	@GetMapping("/books")
	public List<Book> books(@RequestParam(required = false) String q, @RequestParam(required = false) Long category) {
		return s.books(q, category);
	}

	@GetMapping("/books/{id}")
	public Book book(@PathVariable Long id) {
		return s.book(id);
	}

	@GetMapping("/categories")
	public List<Category> categories() {
		return s.categories();
	}
}
