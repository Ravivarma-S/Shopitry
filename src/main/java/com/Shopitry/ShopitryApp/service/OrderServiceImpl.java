package com.Shopitry.ShopitryApp.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Shopitry.ShopitryApp.SeriveInt.OrderService;
import com.Shopitry.ShopitryApp.dto.OrderRequest;
import com.Shopitry.ShopitryApp.entity.Cart;
import com.Shopitry.ShopitryApp.entity.CartItem;
import com.Shopitry.ShopitryApp.entity.Order;
import com.Shopitry.ShopitryApp.entity.OrderItem;
import com.Shopitry.ShopitryApp.entity.Product;
import com.Shopitry.ShopitryApp.entity.User;
import com.Shopitry.ShopitryApp.exception.InsufficientStockException;
import com.Shopitry.ShopitryApp.exception.InvalidOperationException;
import com.Shopitry.ShopitryApp.exception.ResourceNotFoundException;
import com.Shopitry.ShopitryApp.exception.UnauthorizedAccessException;
import com.Shopitry.ShopitryApp.repository.CartRepository;
import com.Shopitry.ShopitryApp.repository.OrderRepository;
import com.Shopitry.ShopitryApp.repository.ProductRepository;
import com.Shopitry.ShopitryApp.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            ProductRepository productRepository,
                            CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    @Override
    @Transactional
    public Order placeDirectOrder(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        if (!product.getIsAvailable()) {
            throw new InvalidOperationException("Product '" + product.getProductName() + "' is currently unavailable");
        }
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(product.getStockQuantity(), request.getQuantity());
        }

        Order order = new Order(user, request.getShippingAddress());
        OrderItem orderItem = new OrderItem(order, product, request.getQuantity());
        order.getOrderItems().add(orderItem);
        order.setTotalAmount(orderItem.getSubtotal());
        order.setStatus(Order.OrderStatus.CONFIRMED);

        // Reduce stock after confirming the order
        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        if (product.getStockQuantity() == 0) {
            product.setIsAvailable(false);
        }
        productRepository.save(product);

        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order placeOrderFromCart(Long userId, String shippingAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for this user"));

        if (cart.getCartItems().isEmpty()) {
            throw new InvalidOperationException("Cannot place order: your cart is empty");
        }

        Order order = new Order(user, shippingAddress);
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();

            if (!product.getIsAvailable()) {
                throw new InvalidOperationException("Product '" + product.getProductName() + "' is no longer available");
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(product.getStockQuantity(), cartItem.getQuantity());
            }

            OrderItem orderItem = new OrderItem(order, product, cartItem.getQuantity());
            order.getOrderItems().add(orderItem);
            total = total.add(orderItem.getSubtotal());

            // Reduce stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            if (product.getStockQuantity() == 0) {
                product.setIsAvailable(false);
            }
            productRepository.save(product);
        }

        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        Order savedOrder = orderRepository.save(order);

        // Clear the cart after successful order
        cart.getCartItems().clear();
        cartRepository.save(cart);

        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Non-admin users can only see their own orders
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!order.getUser().getId().equals(userId)
                && user.getRole() != User.Role.ROLE_ADMIN) {
            throw new UnauthorizedAccessException("You are not authorized to view this order");
        }

        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You are not authorized to cancel this order");
        }
        if (order.getStatus() == Order.OrderStatus.DELIVERED
                || order.getStatus() == Order.OrderStatus.SHIPPED) {
            throw new InvalidOperationException("Cannot cancel an order that has already been shipped or delivered");
        }
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new InvalidOperationException("Order is already cancelled");
        }

        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            product.setIsAvailable(true);
            productRepository.save(product);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}