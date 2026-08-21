package com.example.bookstore.controller;

import com.example.bookstore.dto.*;
import com.example.bookstore.entity.User;
import com.example.bookstore.security.JwtService;
import com.example.bookstore.service.StoreService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;

@RestController
@RequestMapping("/api/auth")
class AuthApiController {
	private final StoreService s;
	private final JwtService jwt;

	AuthApiController(StoreService s, JwtService j) {
		this.s = s;
		this.jwt = j;
	}

	@PostMapping("/register")
	User register(@RequestBody RegisterRequest r) {
		return s.register(r.name(), r.email(), r.password());
	}

	@PostMapping("/login")
	Object login(@RequestBody LoginRequest r) {
		User u = s.login(r.email(), r.password());
		return java.util.Map.of("token", jwt.generate(u.getEmail()), "user", u.getName());
	}
}

@Controller
class AuthController {
	private final StoreService s;

	AuthController(StoreService s) {
		this.s = s;
	}

	@GetMapping({ "/", "/login" })
	String login() {
		return "login";
	}

	@GetMapping("/register")
	String register() {
		return "register";
	}

	@PostMapping("/register")
	String registerForm(@RequestParam String name, @RequestParam String email, @RequestParam String password,
			RedirectAttributes a) {
		try {
			s.register(name, email, password);
			a.addFlashAttribute("success", "Registration successful. Please login.");
			return "redirect:/login";
		} catch (Exception e) {
			a.addFlashAttribute("error", e.getMessage());
			return "redirect:/register";
		}
	}

	@PostMapping("/login")
	String loginForm(@RequestParam String email, @RequestParam String password, HttpSession session,
			RedirectAttributes a) {
		try {
			User u = s.login(email, password);
			session.setAttribute("userId", u.getId());
			session.setAttribute("userName", u.getName());
			return "redirect:/home";
		} catch (Exception e) {
			a.addFlashAttribute("error", e.getMessage());
			return "redirect:/login";
		}
	}

	@GetMapping("/logout")
	String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}
