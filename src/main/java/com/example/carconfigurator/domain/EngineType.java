package com.example.carconfigurator.domain;

import java.math.BigDecimal;

/**
 * Engine/powertrain type.
 */
public enum EngineType {
    PETROL("Petrol", BigDecimal.ZERO),
    DIESEL("Diesel", new BigDecimal("1200")),
    HYBRID("Hybrid", new BigDecimal("3500")),
    ELECTRIC("Electric", new BigDecimal("9800"));

    private final String label;
    private final BigDecimal priceDelta;

    EngineType(String label, BigDecimal priceDelta) {
        this.label = label;
        this.priceDelta = priceDelta;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }

    @Override
    public String toString() {
        return label;
    }
}
