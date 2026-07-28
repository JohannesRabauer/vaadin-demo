package com.example.carconfigurator.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "transmission")
public class Transmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private int speeds;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceDelta;

    public Transmission() {}

    public Transmission(String name, String type, int speeds, BigDecimal priceDelta) {
        this.name = name;
        this.type = type;
        this.speeds = speeds;
        this.priceDelta = priceDelta;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getSpeeds() { return speeds; }
    public void setSpeeds(int speeds) { this.speeds = speeds; }
    public BigDecimal getPriceDelta() { return priceDelta; }
    public void setPriceDelta(BigDecimal priceDelta) { this.priceDelta = priceDelta; }

    @Override
    public String toString() { return name + " (" + speeds + "-speed " + type + ")"; }
}
