package com.example.bookstore.controller;

import com.example.bookstore.service.StoreService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StoreController {
	private final StoreService service;

	public StoreController(StoreService service) {
		this.service = service;
	}

	private Long userId(HttpSession session) {
		return (Long) session.getAttribute("userId");
	}

	@GetMapping("/home")
	public String home(@RequestParam(required = false) String q, @RequestParam(required = false) Long category,
			Model model) {
		model.addAttribute("books", service.books(q, category));
		model.addAttribute("categories", service.categories());
		model.addAttribute("query", q);
		return "home";
	}

	@GetMapping("/books/{id}")
	public String detail(@PathVariable Long id, Model model) {
		model.addAttribute("book", service.book(id));
		return "book-details";
	}

	@PostMapping("/cart/add")
	public String addToCart(@RequestParam Long bookId, @RequestParam(defaultValue = "1") int quantity,
			HttpSession session, RedirectAttributes attributes) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		try {
			service.addCart(uid, bookId, quantity);
			attributes.addFlashAttribute("success", "Book added to cart.");
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/cart";
	}

	@GetMapping("/cart")
	public String cart(HttpSession session, Model model) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		model.addAttribute("items", service.cart(uid));
		model.addAttribute("total", service.total(uid));
		return "cart";
	}

	@PostMapping("/cart/update")
	public String updateCart(@RequestParam Long itemId, @RequestParam int quantity, HttpSession session,
			RedirectAttributes attributes) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		try {
			service.updateCart(uid, itemId, quantity);
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/cart";
	}

	@PostMapping("/cart/remove")
	public String removeCart(@RequestParam Long itemId, HttpSession session, RedirectAttributes attributes) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		try {
			service.removeCart(uid, itemId);
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/cart";
	}

	@GetMapping("/checkout")
	public String checkout(HttpSession session, Model model, RedirectAttributes attributes) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		if (service.cart(uid).isEmpty()) {
			attributes.addFlashAttribute("error", "Your cart is empty.");
			return "redirect:/cart";
		}
		model.addAttribute("items", service.cart(uid));
		model.addAttribute("total", service.total(uid));
		return "checkout";
	}

	@PostMapping("/checkout")
	public String checkout(@RequestParam String address, @RequestParam String paymentMethod, HttpSession session,
			RedirectAttributes attributes) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		try {
			service.placeOrder(uid, address, paymentMethod);
			attributes.addFlashAttribute("success", "Order placed successfully.");
			return "redirect:/orders";
		} catch (Exception e) {
			attributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/checkout";
		}
	}

	@GetMapping("/orders")
	public String orders(HttpSession session, Model model) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		model.addAttribute("orders", service.orders(uid));
		return "orders";
	}

	@GetMapping("/orders/{id}")
	public String orderDetails(@PathVariable Long id, HttpSession session, Model model) {
		Long uid = userId(session);
		if (uid == null)
			return "redirect:/login";
		model.addAttribute("order", service.order(uid, id));
		return "order-details";
	}
}
