package org.example;

import org.example.Order.Order;
import org.example.Product.BulkProduct;
import org.example.Product.FragileProduct;
import org.example.Product.Product;
import org.example.Product.RegularProduct;

import java.util.ArrayList;
import java.util.List;

public class Store {
    private final List<Product> catalog = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextOrderNumber = 1001;

    public Store() {
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));
    }

    public List<Product> getCatalog() {
        return List.copyOf(catalog);
    }

    public Product findProduct(String productId) {
        String wanted = (productId == null) ? "" : productId;
        for (Product p : catalog) {
            if (p.getId().equalsIgnoreCase(wanted)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Product not found: " + wanted);
    }

    public Order createOrder(String customerName) {
        Order order = new Order("ORD-" + nextOrderNumber, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    public Order findOrder(String orderId) {
        String wanted = (orderId == null) ? "" : orderId;
        for (Order o : orders) {
            if (o.getOrderId().equalsIgnoreCase(wanted)) {
                return o;
            }
        }
        throw new IllegalArgumentException("Order not found: " + wanted);
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
