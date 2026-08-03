package com.example.carconfigurator.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A selectable exterior color, identified by a human readable name and
 * its hex code, with an optional price delta for special/metallic finishes.
 */
@Entity
@Table(name = "car_color")
public class CarColor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String hexCode;

    private BigDecimal priceDelta;

    public CarColor() {
    }

    public CarColor(String name, String hexCode, BigDecimal priceDelta) {
        this.name = name;
        this.hexCode = hexCode;
        this.priceDelta = priceDelta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHexCode() {
        return hexCode;
    }

    public void setHexCode(String hexCode) {
        this.hexCode = hexCode;
    }

    public BigDecimal getPriceDelta() {
        return priceDelta;
    }

    public void setPriceDelta(BigDecimal priceDelta) {
        this.priceDelta = priceDelta;
    }

    @Override
    public String toString() {
        return name;
    }
}
