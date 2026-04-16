package com.Shopitry.ShopitryApp.SeriveInt;



import java.util.List;

import com.Shopitry.ShopitryApp.dto.OrderRequest;
import com.Shopitry.ShopitryApp.entity.Order;

public interface OrderService {
    Order placeDirectOrder(Long userId, OrderRequest request);
    Order placeOrderFromCart(Long userId, String shippingAddress);
    Order getOrderById(Long orderId, Long userId);
    List<Order> getOrdersByUserId(Long userId);
    List<Order> getAllOrders();
    Order updateOrderStatus(Long orderId, Order.OrderStatus status);
    Order cancelOrder(Long orderId, Long userId);
}
