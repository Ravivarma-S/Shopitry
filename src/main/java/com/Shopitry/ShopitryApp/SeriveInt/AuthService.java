package com.Shopitry.ShopitryApp.SeriveInt;

import com.Shopitry.ShopitryApp.dto.AuthResponse;
import com.Shopitry.ShopitryApp.dto.LoginRequest;
import com.Shopitry.ShopitryApp.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}