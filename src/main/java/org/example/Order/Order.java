package org.example.Order;

import org.example.Payment.PaymentMethod;
import org.example.Product.Product;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private static final int MAX_QUANTITY = 50;

    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private String paymentMethodName = "";
    private double paymentFee = 0;
    private double amountPaid = 0;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public OrderStatus getStatus() { return status; }
    public String getPaymentMethodName() { return paymentMethodName; }
    public double getPaymentFee() { return paymentFee; }
    public double getAmountPaid() { return amountPaid; }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderItem addItem(Product product, int quantity) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status);
        }
        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }
        OrderItem existing = findLine(product.getId());
        if (existing != null) {
            existing.increaseQuantity(quantity);
            return existing;
        }
        OrderItem line = new OrderItem(product, quantity);
        items.add(line);
        return line;
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status);
        }
        OrderItem line = (productId == null) ? null : findLine(productId);
        if (line == null) {
            throw new IllegalArgumentException("Product " + productId + " is not in order " + orderId + ".");
        }
        items.remove(line);
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem line : items) {
            total += line.getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method is required.");
        }
        if (!status.canMoveTo(OrderStatus.PAID)) {
            throw new IllegalStateException(moveError(OrderStatus.PAID));
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }
        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double toPay = total + fee;
        if (method.pay(toPay)) {
            paymentMethodName = method.getName();
            paymentFee = fee;
            amountPaid = toPay;
            moveTo(OrderStatus.PAID);
            return true;
        }
        return false;
    }

    public void ship() {
        moveTo(OrderStatus.SHIPPED);
    }

    public void deliver() {
        moveTo(OrderStatus.DELIVERED);
    }

    public double cancel() {
        OrderStatus before = status;
        moveTo(OrderStatus.CANCELLED);
        return (before == OrderStatus.PAID) ? calculateTotal() : 0.00;
    }

    private OrderItem findLine(String productId) {
        for (OrderItem line : items) {
            if (line.getProduct().getId().equalsIgnoreCase(productId)) {
                return line;
            }
        }
        return null;
    }

    private String moveError(OrderStatus next) {
        return "Cannot move order " + orderId + " from " + status + " to " + next + ".";
    }

    private void moveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(moveError(next));
        }
        status = next;
    }
}
