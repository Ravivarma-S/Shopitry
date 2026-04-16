package com.Shopitry.ShopitryApp.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Shopitry.ShopitryApp.SeriveInt.AuthService;
import com.Shopitry.ShopitryApp.dto.ApiResponse;
import com.Shopitry.ShopitryApp.dto.AuthResponse;
import com.Shopitry.ShopitryApp.dto.LoginRequest;
import com.Shopitry.ShopitryApp.dto.RegisterRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest request) {
        AuthResponse authResponse = authService.register(request);
        return new ResponseEntity<>(
                ApiResponse.success("User registered successfully", authResponse),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        return new ResponseEntity<>(
                ApiResponse.success("Login successful", authResponse),
                HttpStatus.OK
        );
    }
}