package com.example.bookstore.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
	@ExceptionHandler(CartApiController.ApiException.class)
	public ResponseEntity<Map<String, Object>> api(CartApiController.ApiException ex) {
		return ResponseEntity.status(ex.getStatus()).body(Map.of("timestamp", LocalDateTime.now(), "status",
				ex.getStatus().value(), "error", ex.getStatus().getReasonPhrase(), "message", ex.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> badRequest(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(Map.of("timestamp", LocalDateTime.now(), "status", 400, "error",
				"Bad Request", "message", ex.getMessage()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<Map<String, Object>> state(IllegalStateException ex) {
		return ResponseEntity.badRequest().body(Map.of("timestamp", LocalDateTime.now(), "status", 400, "error",
				"Bad Request", "message", ex.getMessage()));
	}
}
