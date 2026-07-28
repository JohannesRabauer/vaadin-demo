package com.example.carconfigurator.model;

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
    private String hexCode;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceDelta;

    @Column(nullable = false)
    private String colorType;

    public CarColor() {}

    public CarColor(String name, String hexCode, BigDecimal priceDelta, String colorType) {
        this.name = name;
        this.hexCode = hexCode;
        this.priceDelta = priceDelta;
        this.colorType = colorType;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHexCode() { return hexCode; }
    public void setHexCode(String hexCode) { this.hexCode = hexCode; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public void setPriceDelta(BigDecimal priceDelta) { this.priceDelta = priceDelta; }
    public String getColorType() { return colorType; }
    public void setColorType(String colorType) { this.colorType = colorType; }

    @Override
    public String toString() { return name + " (" + colorType + ")"; }
}
