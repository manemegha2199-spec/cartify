package com.smartecart.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {

		Map<String, Object> error = new HashMap<>();

		error.put("timestamp", LocalDateTime.now());
		error.put("error", ex.getMessage());
		error.put("status", HttpStatus.BAD_REQUEST.value());

		return ResponseEntity.badRequest().body(error);
	}
	
	@ExceptionHandler(ProductOutOfStockException.class)
	public ResponseEntity<?> handleStock(ProductOutOfStockException ex){

	    Map<String,Object> error = new HashMap<>();

	    error.put("error", ex.getMessage());

	    return ResponseEntity.badRequest().body(error);
	}
}