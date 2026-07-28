package com.example.carconfigurator.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "car_color")
public class CarColor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 7)
    private String hexCode; // e.g. #FF0000

    @Column(nullable = false)
    private BigDecimal priceDelta;

    public CarColor() {}

    public CarColor(String name, String hexCode, BigDecimal priceDelta) {
        this.name = name;
        this.hexCode = hexCode;
        this.priceDelta = priceDelta;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHexCode() { return hexCode; }
    public void setHexCode(String hexCode) { this.hexCode = hexCode; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public void setPriceDelta(BigDecimal priceDelta) { this.priceDelta = priceDelta; }

    @Override
    public String toString() { return name + " (" + hexCode + ")"; }
}
