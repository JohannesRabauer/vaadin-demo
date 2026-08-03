package com.example.carconfigurator.entity;

import java.math.BigDecimal;

/**
 * Engine / powertrain type.
 */
public enum EngineType {
    PETROL("Petrol", "1.5L Turbo Petrol", new BigDecimal("0")),
    DIESEL("Diesel", "2.0L TDI Diesel", new BigDecimal("1200")),
    ELECTRIC("Electric", "80 kWh Electric Motor", new BigDecimal("8500")),
    HYBRID("Hybrid", "1.8L Hybrid Synergy Drive", new BigDecimal("3200"));

    private final String label;
    private final String description;
    private final BigDecimal priceDelta;

    EngineType(String label, String description, BigDecimal priceDelta) {
        this.label = label;
        this.description = description;
        this.priceDelta = priceDelta;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }
}
