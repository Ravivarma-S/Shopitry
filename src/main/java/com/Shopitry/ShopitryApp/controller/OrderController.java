package com.Shopitry.ShopitryApp.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.Shopitry.ShopitryApp.SeriveInt.OrderService;
import com.Shopitry.ShopitryApp.dto.ApiResponse;
import com.Shopitry.ShopitryApp.dto.OrderRequest;
import com.Shopitry.ShopitryApp.entity.Order;
import com.Shopitry.ShopitryApp.service.UserPrincipal;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ─── End-user: Buy Now (direct single-product order) ─────────────────────

    @PostMapping("/buy-now")
    public ResponseEntity<ApiResponse<Order>> buyNow(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody OrderRequest request) {
        Order order = orderService.placeDirectOrder(principal.getId(), request);
        return new ResponseEntity<>(
                ApiResponse.success("Order placed successfully", order),
                HttpStatus.CREATED
        );
    }

    // ─── End-user: Checkout from cart ─────────────────────────────────────────

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<Order>> checkoutFromCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String shippingAddress) {
        Order order = orderService.placeOrderFromCart(principal.getId(), shippingAddress);
        return new ResponseEntity<>(
                ApiResponse.success("Order placed successfully from cart", order),
                HttpStatus.CREATED
        );
    }

    // ─── End-user: View own order by ID ───────────────────────────────────────

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Order>> getOrderById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId, principal.getId());
        return new ResponseEntity<>(
                ApiResponse.success(order),
                HttpStatus.OK
        );
    }

    // ─── End-user: View own order history ─────────────────────────────────────

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<Order>>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<Order> orders = orderService.getOrdersByUserId(principal.getId());
        return new ResponseEntity<>(
                ApiResponse.success(orders),
                HttpStatus.OK
        );
    }

    // ─── End-user: Cancel own order ───────────────────────────────────────────

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<Order>> cancelOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long orderId) {
        Order order = orderService.cancelOrder(orderId, principal.getId());
        return new ResponseEntity<>(
                ApiResponse.success("Order cancelled successfully", order),
                HttpStatus.OK
        );
    }

    // ─── Admin: View all orders ────────────────────────────────────────────────

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return new ResponseEntity<>(
                ApiResponse.success(orders),
                HttpStatus.OK
        );
    }

    // ─── Admin: Update order status ────────────────────────────────────────────

    @PutMapping("/admin/{orderId}/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam Order.OrderStatus status) {
        Order order = orderService.updateOrderStatus(orderId, status);
        return new ResponseEntity<>(
                ApiResponse.success("Order status updated to " + status, order),
                HttpStatus.OK
        );
    }
}
