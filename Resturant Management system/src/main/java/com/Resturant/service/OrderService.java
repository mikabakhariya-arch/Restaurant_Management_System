package com.Resturant.service;

import com.Resturant.model.Order;
import com.Resturant.model.OrderItem;
import java.util.List;

/**
 * Order Service Interface
 * Defines all order-related business operations
 */
public interface OrderService {
    
    // ========== Order Management ==========
    
    /**
     * Create a new order
     * @param order Order to create
     * @return order ID if successful, 0 otherwise
     */
    int createOrder(Order order);
    
    /**
     * Get order by ID
     * @param orderId order ID
     * @return Order object
     */
    Order getOrderById(int orderId);
    
    /**
     * Get all orders
     * @return List of all orders
     */
    List<Order> getAllOrders();
    
    /**
     * Get orders by user ID
     * @param userId user ID
     * @return List of user's orders
     */
    List<Order> getOrdersByUserId(int userId);
    
    /**
     * Get orders by status
     * @param status order status
     * @return List of orders with status
     */
    List<Order> getOrdersByStatus(String status);
    
    /**
     * Update order status
     * @param orderId order ID
     * @param status new status
     * @return true if update successful
     */
    boolean updateOrderStatus(int orderId, String status);
    
    /**
     * Cancel order
     * @param orderId order ID
     * @return true if cancellation successful
     */
    boolean cancelOrder(int orderId);
    
    // ========== Order Items Management ==========
    
    /**
     * Add item to order
     * @param orderItem OrderItem to add
     * @return true if addition successful
     */
    boolean addOrderItem(OrderItem orderItem);
    
    /**
     * Get order items by order ID
     * @param orderId order ID
     * @return List of order items
     */
    List<OrderItem> getOrderItemsByOrderId(int orderId);
    
    /**
     * Remove item from order
     * @param itemId order item ID
     * @return true if removal successful
     */
    boolean removeOrderItem(int itemId);
    
    // ========== Order Statistics ==========
    
    /**
     * Get total number of orders
     * @return total orders count
     */
    int getTotalOrdersCount();
    
    /**
     * Get order count by status
     * @param status order status
     * @return count of orders with status
     */
    int getOrderCountByStatus(String status);
    
    /**
     * Get total revenue
     * @return total revenue from completed orders
     */
    double getTotalRevenue();
    
    /**
     * Get today's orders
     * @return List of today's orders
     */
    List<Order> getTodaysOrders();
    
    /**
     * Get pending orders count
     * @return number of pending orders
     */
    int getPendingOrdersCount();
}