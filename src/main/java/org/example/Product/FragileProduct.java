package org.example.Product;

public class FragileProduct extends Product {
    private double packagingFee;
    public FragileProduct(String id, String name, double basePrice, double packagingFee) {
        super(id, name, basePrice);
        if (packagingFee < 0) {
            throw new IllegalArgumentException("Packaging fee cannot be negative.");
        }
        this.packagingFee = packagingFee;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        return (getBasePrice() + packagingFee) * quantity;
    }

    @Override
    // helped by claude ai
    public String getPricingNote() {
        double rounded = Math.round(packagingFee * 100) / 100.0;
        String fee = String.valueOf(rounded);
        if (fee.indexOf('.') == fee.length() - 2) {
            fee = fee + "0";
        }
        return "+ " + fee + " packaging fee per unit";
    }
}
