package org.example.Order;

import org.example.Product.Product;

public class OrderItem {
    private static final int MAX_QUANTITY = 50;

    private final Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    public void increaseQuantity(int extra) {
        if (extra < 1) {
            throw new IllegalArgumentException("Extra quantity must be at least 1.");
        }
        if (quantity + extra > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY
                    + ". The line already has " + quantity + ".");
        }
        quantity += extra;
    }
}
