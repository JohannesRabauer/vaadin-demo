package com.example.carconfigurator.domain;

import java.math.BigDecimal;

/**
 * Gearbox / transmission type.
 */
public enum TransmissionType {
    MANUAL("Manual", BigDecimal.ZERO),
    AUTOMATIC("Automatic", new BigDecimal("1800")),
    DUAL_CLUTCH("Dual-Clutch", new BigDecimal("2600"));

    private final String label;
    private final BigDecimal priceDelta;

    TransmissionType(String label, BigDecimal priceDelta) {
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
