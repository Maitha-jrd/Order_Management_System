package org.example.Payment;

public class CardPayment implements PaymentMethod {
    private final String cardHolderName;
    private final String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card holder name cannot be empty.");
        }
        if (cardNumber == null || !isDigits(cardNumber, 16)) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Available limit must be greater than 0.");
        }
        this.cardHolderName = cardHolderName;
        this.cardNumber = cardNumber;
        this.availableLimit = availableLimit;
    }

    private static boolean isDigits(String text, int length) {
        if (text.length() != length) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * 0.02;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }
}
