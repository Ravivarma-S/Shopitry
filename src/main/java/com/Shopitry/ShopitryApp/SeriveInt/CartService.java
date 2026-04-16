package com.Shopitry.ShopitryApp.SeriveInt;

import com.Shopitry.ShopitryApp.dto.CartRequest;
import com.Shopitry.ShopitryApp.entity.Cart;

public interface CartService {
    Cart getCartByUserId(Long userId);
    Cart addItemToCart(Long userId, CartRequest request);
    Cart updateCartItemQuantity(Long userId, Long productId, Integer quantity);
    Cart removeItemFromCart(Long userId, Long productId);
    void clearCart(Long userId);
}