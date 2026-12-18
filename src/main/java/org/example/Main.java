package org.example;

import org.example.Order.Order;
import org.example.Order.OrderItem;
import org.example.Payment.CardPayment;
import org.example.Payment.CashOnDelivery;
import org.example.Payment.PaymentMethod;
import org.example.Payment.WalletPayment;
import org.example.Product.Product;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final Store store = new Store();

    private static void printMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    // helped by claude ai
    public static String readLine() {
        if (!input.hasNextLine()) {
            System.out.println("Goodbye!");
            System.exit(0);
        }
        return input.nextLine();
    }
    //
    public static int readInt() {
        return Integer.parseInt(readLine());
    }

    public static double readDouble() {
        return Double.parseDouble(readLine());
    }
// helped by claude ai
    public static String money(double amount) {
        double rounded = Math.round(amount * 100) / 100.0;
        String text = String.valueOf(rounded);
        if (text.indexOf('.') == text.length() - 2) {
            text = text + "0";
        }
        return text;
    }
//


    public static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        for (Product p : store.getCatalog()) {
            System.out.println(p.getId() + " | " + p.getName() + " | " + money(p.getBasePrice())
                    + " | " + p.getPricingNote());
        }
    }

    public static void createOrder() {
        System.out.print("Customer name: ");
        Order order = store.createOrder(readLine());
        System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName()
                + ". Status: " + order.getStatus());
    }

    public static void addProduct() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        System.out.print("Product ID: ");
        Product product = store.findProduct(readLine());
        System.out.print("Quantity: ");
        int quantity = readInt();

        OrderItem line = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to " + order.getOrderId()
                + ". Now: quantity " + line.getQuantity() + ", line total " + money(line.getTotal()));
    }

    public static void removeProduct() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        System.out.print("Product ID: ");
        String productId = readLine();

        order.removeItem(productId);
        System.out.println("Removed " + productId.toUpperCase() + " from " + order.getOrderId()
                + ". New total: " + money(order.calculateTotal()));
    }

    public static void viewOrder() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());

        System.out.println("---------------------------------------");
        System.out.println("Order: " + order.getOrderId() + "    Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println("---------------------------------------");

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            int number = 1;
            for (OrderItem line : items) {
                System.out.println(number + " | " + line.getProduct().getName()
                        + " | Qty: " + line.getQuantity()
                        + " | Line total: " + money(line.getTotal()));
                number++;
            }
        }

        System.out.println("---------------------------------------");
        System.out.println("Order Total: " + money(order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
        }
    }

    public static void payOrder() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        System.out.print("Choose method: ");
        int type = readInt();


        PaymentMethod method;
        if (type == 1) {
            method = new CashOnDelivery();
        } else if (type == 2) {
            System.out.print("Card holder name: ");
            String holder = readLine();
            System.out.print("Card number: ");
            String number = readLine().trim();
            System.out.print("Available limit: ");
            double limit = readDouble();
            method = new CardPayment(holder, number, limit);
        } else if (type == 3) {
            System.out.print("Phone number: ");
            String phone = readLine();
            System.out.print("Balance: ");
            double balance = readDouble();
            method = new WalletPayment(phone, balance);
        } else {
            throw new IllegalArgumentException("Invalid payment method. Choose 1, 2 or 3.");
        }

        if (order.pay(method)) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + money(order.calculateTotal())
                    + " | Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order "
                    + order.getOrderId() + " is still " + order.getStatus() + ".");
        }
    }

    public static void shipOrder() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    public static void deliverOrder() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    public static void cancelOrder() {
        System.out.print("Order ID: ");
        Order order = store.findOrder(readLine());
        double refund = order.cancel();

        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.println("Refund: " + money(refund) + " (the payment fee of "
                    + money(order.getPaymentFee()) + " is not refunded)");
        } else {
            System.out.println("No refund needed: no payment was taken.");
        }
    }

    public static void viewAllOrders() {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        for (Order o : orders) {
            System.out.println(o.getOrderId() + " | " + o.getCustomerName()
                    + " | Lines: " + o.getItems().size()
                    + " | Total: " + money(o.calculateTotal())
                    + " | " + o.getStatus());
        }
    }



    public static void main(String[] args) {
        int choice = -1;
        do {
            printMenu();
            System.out.print("Choose an option: ");
            try {
                choice = readInt();
                switch (choice) {
                    case 1: viewProducts(); break;
                    case 2: createOrder(); break;
                    case 3: addProduct(); break;
                    case 4: removeProduct(); break;
                    case 5: viewOrder(); break;
                    case 6: payOrder(); break;
                    case 7: shipOrder(); break;
                    case 8: deliverOrder(); break;
                    case 9: cancelOrder(); break;
                    case 10: viewAllOrders(); break;
                    case 0: System.out.println("Goodbye!"); break;
                    default: System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (NumberFormatException e) {
                choice = -1;
                System.out.println("Error: Please enter a valid number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }
}