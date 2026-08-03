package com.example.carconfigurator.entity;

/**
 * Trim/tier level of a car variant. Each tier adds a price premium over the base model price.
 */
public enum VariantTier {
    BASE("Base", java.math.BigDecimal.ZERO),
    SPORT("Sport", new java.math.BigDecimal("4500")),
    LUXURY("Luxury", new java.math.BigDecimal("9500"));

    private final String label;
    private final java.math.BigDecimal priceDelta;

    VariantTier(String label, java.math.BigDecimal priceDelta) {
        this.label = label;
        this.priceDelta = priceDelta;
    }

    public String getLabel() {
        return label;
    }

    public java.math.BigDecimal getPriceDelta() {
        return priceDelta;
    }
}
