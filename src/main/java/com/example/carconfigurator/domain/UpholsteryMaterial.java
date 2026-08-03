package com.example.carconfigurator.domain;

import java.math.BigDecimal;

/**
 * Upholstery material option, selectable via a MultiSelectComboBox.
 */
public enum UpholsteryMaterial {
    FABRIC("Fabric", BigDecimal.ZERO),
    LEATHERETTE("Leatherette", new BigDecimal("650")),
    LEATHER("Full Leather", new BigDecimal("1800")),
    ALCANTARA("Alcantara", new BigDecimal("2500")),
    VEGAN_LEATHER("Vegan Leather", new BigDecimal("1200"));

    private final String label;
    private final BigDecimal priceDelta;

    UpholsteryMaterial(String label, BigDecimal priceDelta) {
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
