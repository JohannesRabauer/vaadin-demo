package com.example.carconfigurator.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "engine")
public class Engine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String fuelType;

    @Column(nullable = false)
    private int powerHp;

    @Column(nullable = false)
    private String displacement;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceDelta;

    public Engine() {}

    public Engine(String name, String fuelType, int powerHp, String displacement, BigDecimal priceDelta) {
        this.name = name;
        this.fuelType = fuelType;
        this.powerHp = powerHp;
        this.displacement = displacement;
        this.priceDelta = priceDelta;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public int getPowerHp() { return powerHp; }
    public void setPowerHp(int powerHp) { this.powerHp = powerHp; }
    public String getDisplacement() { return displacement; }
    public void setDisplacement(String displacement) { this.displacement = displacement; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public void setPriceDelta(BigDecimal priceDelta) { this.priceDelta = priceDelta; }

    @Override
    public String toString() { return name + " (" + powerHp + " hp)"; }
}
