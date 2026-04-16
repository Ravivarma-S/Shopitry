package com.Shopitry.ShopitryApp.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.Shopitry.ShopitryApp.SeriveInt.CartService;
import com.Shopitry.ShopitryApp.dto.ApiResponse;
import com.Shopitry.ShopitryApp.dto.CartRequest;
import com.Shopitry.ShopitryApp.entity.Cart;
import com.Shopitry.ShopitryApp.service.UserPrincipal;

@RestController
@RequestMapping("/api/cart")
public class CartController {
	

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Cart>> getCart( UserPrincipal principal) 
    {
        Cart cart = cartService.getCartByUserId(principal.getId());
        return new ResponseEntity<>(
                ApiResponse.success(cart),
                HttpStatus.OK
        );
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Cart>> addToCart(
             UserPrincipal principal,
            @RequestBody CartRequest request) {
        Cart cart = cartService.addItemToCart(principal.getId(), request);
        return new ResponseEntity<>(
                ApiResponse.success("Item added to cart", cart),
                HttpStatus.OK
        );
    }

    @PutMapping("/update/{productId}")
    public ResponseEntity<ApiResponse<Cart>> updateCartItem(
            UserPrincipal principal,
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        Cart cart = cartService.updateCartItemQuantity(principal.getId(), productId, quantity);
        return new ResponseEntity<>(
                ApiResponse.success("Cart updated", cart),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<ApiResponse<Cart>> removeFromCart(
           UserPrincipal principal,
            @PathVariable Long productId) {
        Cart cart = cartService.removeItemFromCart(principal.getId() , productId);
        return new ResponseEntity<>(
                ApiResponse.success("Item removed from cart", cart),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<String>> clearCart(
             UserPrincipal principal) {
        cartService.clearCart(principal.getId());
        return new ResponseEntity<>(
                ApiResponse.success("Cart cleared", "All items removed"),
                HttpStatus.OK
        );
    }
}