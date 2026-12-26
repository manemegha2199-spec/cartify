package com.smartecart.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartecart.dtos.AuthResponse;
import com.smartecart.dtos.LoginRequest;
import com.smartecart.dtos.RegisterRequest;
import com.smartecart.service.AuthService;
import com.smartecart.service.TokenBlacklistService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	
	private final TokenBlacklistService tokenBlacklistService;

	@PostMapping("/register")
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {

		String token = authService.register(request);

		return new AuthResponse(token);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {

		String token = authService.login(request);

		return new AuthResponse(token);
	}
	
	@PostMapping("/logout")
	public ResponseEntity<String> logout(HttpServletRequest request) {

	    String header = request.getHeader("Authorization");

	    if (header != null && header.startsWith("Bearer ")) {

	        String token = header.substring(7);

	        tokenBlacklistService.blacklistToken(token);
	    }

	    return ResponseEntity.ok("Logged out successfully");
	}
}
