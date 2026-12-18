package org.example.Payment;

public class WalletPayment implements PaymentMethod{
    private final String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || !isValidPhone(phoneNumber)) {
            throw new IllegalArgumentException("Phone number must be 11 digits and start with 01.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    private static boolean isValidPhone(String phone) {
        if (phone.length() != 11 || !phone.startsWith("01")) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}
