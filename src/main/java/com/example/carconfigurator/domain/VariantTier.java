package com.example.carconfigurator.domain;

import java.math.BigDecimal;

/**
 * Trim/tier level of the configured car.
 */
public enum VariantTier {
    BASE("Base", BigDecimal.ZERO),
    SPORT("Sport", new BigDecimal("4500")),
    LUXURY("Luxury", new BigDecimal("8900"));

    private final String label;
    private final BigDecimal priceDelta;

    VariantTier(String label, BigDecimal priceDelta) {
        this.label = label;
        this.priceDelta = priceDelta;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }
}
