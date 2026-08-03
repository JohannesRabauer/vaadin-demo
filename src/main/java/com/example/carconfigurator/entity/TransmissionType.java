package com.example.carconfigurator.entity;

import java.math.BigDecimal;

/**
 * Gearbox / transmission type.
 */
public enum TransmissionType {
    MANUAL("6-Speed Manual", BigDecimal.ZERO),
    AUTOMATIC("8-Speed Automatic", new BigDecimal("1500")),
    DUAL_CLUTCH("7-Speed Dual-Clutch (DSG)", new BigDecimal("2200"));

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
}
