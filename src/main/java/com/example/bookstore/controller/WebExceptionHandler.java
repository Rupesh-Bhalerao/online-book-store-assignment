package com.example.bookstore.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@ControllerAdvice
public class WebExceptionHandler {
	@ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
	public String handleStoreException(Exception ex, Model model) {
		model.addAttribute("message", ex.getMessage() == null ? "Something went wrong." : ex.getMessage());
		return "error";
	}
}
